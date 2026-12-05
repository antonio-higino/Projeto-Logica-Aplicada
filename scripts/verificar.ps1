param(
    [ValidateSet('Tudo', 'Java', 'Demo', 'Sintaxe', 'Estatico', 'EstaticoCompleto', 'Dinamico', 'Contraprova')]
    [string]$Modo = 'Tudo',
    [string]$OpenJmlHome = $env:OPENJML_HOME,
    [int]$LimitePorMetodo = 30
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $false
$projectRoot = Split-Path -Parent $PSScriptRoot
$previousConsoleInputEncoding = [Console]::InputEncoding
$previousConsoleOutputEncoding = [Console]::OutputEncoding
$previousPipelineEncoding = $OutputEncoding
$javaConsoleOptions = @('-Dstdout.encoding=UTF-8', '-Dstderr.encoding=UTF-8')
$jdkConsoleOptions = @('-J-Dstdout.encoding=UTF-8', '-J-Dstderr.encoding=UTF-8')
Push-Location -LiteralPath $projectRoot
try {
    # O PowerShell decodifica a saida nativa usando Console.OutputEncoding.
    # Alinha a captura, a exibicao e a entrada de pipelines com o UTF-8 do Java.
    $utf8ConsoleEncoding = New-Object System.Text.UTF8Encoding -ArgumentList $false
    [Console]::InputEncoding = $utf8ConsoleEncoding
    [Console]::OutputEncoding = $utf8ConsoleEncoding
    $OutputEncoding = $utf8ConsoleEncoding
    New-Item -ItemType Directory -Force -Path build, build/logs, build/classes, build/rac | Out-Null
    $core = @(Get-ChildItem src/br/ufrn/imd/modelo, src/br/ufrn/imd/dao -Filter '*.java' | Sort-Object FullName | ForEach-Object FullName)
    $java = (Get-Command java -ErrorAction Stop).Source
    $javac = (Get-Command javac -ErrorAction Stop).Source
    $jar = (Get-Command jar -ErrorAction Stop).Source

    function Invoke-Recorded {
        param([string]$Name, [string]$Executable, [string[]]$Arguments, [switch]$ExpectedFailure)
        Write-Host "[$Name]"
        $toolName = [System.IO.Path]::GetFileNameWithoutExtension($Executable).ToLowerInvariant()
        if ($toolName -eq 'java') {
            $Arguments = $javaConsoleOptions + $Arguments
        } elseif ($toolName -in @('javac', 'jar', 'openjml')) {
            $Arguments = $jdkConsoleOptions + $Arguments
        }
        $previousPreference = $ErrorActionPreference
        try {
            # Java -version usa stderr, inclusive quando termina com sucesso.
            $ErrorActionPreference = 'Continue'
            $captured = @(& $Executable @Arguments 2>&1 | ForEach-Object {
                $line = "$_"
                Write-Host $line
                $line
            })
            $code = $LASTEXITCODE
        } finally {
            $ErrorActionPreference = $previousPreference
        }
        $captured | Set-Content -LiteralPath "build/logs/$Name.log" -Encoding UTF8
        if ($ExpectedFailure) {
            if ($code -eq 0 -or ($captured -join "`n") -notmatch 'Postcondition') {
                throw 'A contraprova deveria falhar especificamente na pos-condicao.'
            }
        } elseif ($code -ne 0) {
            throw "$Name terminou com codigo $code. Consulte build/logs/$Name.log."
        }
    }

    Invoke-Recorded -Name ambiente-java -Executable $java -Arguments @('-version')
    Invoke-Recorded -Name ambiente-javac -Executable $javac -Arguments @('-version')
    $compilerVersion = (& $javac @jdkConsoleOptions -version 2>&1 | Out-String)
    if ($compilerVersion -notmatch '^javac 21\.') { throw 'Use o JDK 21 no PATH para reproduzir esta entrega.' }

    if ($Modo -in @('Tudo', 'Java', 'Demo')) {
        Invoke-Recorded -Name javac -Executable $javac -Arguments (@('--release', '21', '-encoding', 'UTF-8', '-Xlint:all', '-Werror', '-d', 'build/classes') + $core + @('tests/RestauranteTest.java', 'tests/EntradaInvalidaJavaTest.java', 'tests/Demonstracao.java'))
        if ($Modo -eq 'Demo') {
            Invoke-Recorded -Name demonstracao -Executable $java -Arguments @('-ea', '-cp', 'build/classes', 'Demonstracao')
        } else {
            Invoke-Recorded -Name testes-java -Executable $java -Arguments @('-ea', '-cp', 'build/classes', 'RestauranteTest')
            Invoke-Recorded -Name entradas-invalidas-java -Executable $java -Arguments @('-ea', '-cp', 'build/classes', 'EntradaInvalidaJavaTest')
        }
    }

    if ($Modo -notin @('Java', 'Demo')) {
        if (-not $OpenJmlHome) {
            $command = Get-Command openjml.bat, openjml -ErrorAction SilentlyContinue | Select-Object -First 1
            if (-not $command) { throw 'Defina OPENJML_HOME com a pasta do OpenJML 21 ou adicione openjml ao PATH.' }
            $OpenJmlHome = Split-Path -Parent $command.Source
        }
        $OpenJmlHome = (Resolve-Path -LiteralPath $OpenJmlHome).Path
        $openjml = Join-Path $OpenJmlHome 'openjml.bat'
        if (-not (Test-Path -LiteralPath $openjml)) { throw "OpenJML nao encontrado em $OpenJmlHome" }
        Invoke-Recorded -Name ambiente-openjml -Executable $openjml -Arguments @('--version')
        $common = @('--release', '21', '-encoding', 'UTF-8', '-sourcepath', 'src')

        if ($Modo -in @('Tudo', 'Sintaxe')) {
            Invoke-Recorded -Name sintaxe -Executable $openjml -Arguments (@('--check', '--keys=ESC', '-Werror') + $common + $core)
        }
        if ($Modo -in @('Tudo', 'Estatico', 'EstaticoCompleto')) {
            $selection = @()
            if ($Modo -ne 'EstaticoCompleto') {
                $manifest = Get-Content docs/esc-metodos.json -Raw | ConvertFrom-Json
                $selection = @('--method=' + ($manifest.metodos -join ','))
            }
            $escName = if ($Modo -eq 'EstaticoCompleto') { 'esc-completo' } else { 'esc' }
            Invoke-Recorded -Name $escName -Executable $openjml -Arguments (@('--esc', '--keys=ESC', '--progress', '--show-summary', "--timeout-method=$LimitePorMetodo") + $selection + $common + $core)
        }
        if ($Modo -in @('Tudo', 'Dinamico')) {
            $runtimeJar = Join-Path $OpenJmlHome 'jmlruntime.jar'
            if (-not (Test-Path -LiteralPath $runtimeJar)) { throw 'jmlruntime.jar nao encontrado.' }
            $runtimePath = "build/rac;$runtimeJar"
            # A distribuicao Windows 21.0.29 deixa os tipos JML fora de jmlruntime.jar.
            # Gera uma ponte local somente quando os tipos estao no JDK expandido do OpenJML.
            $expandedBase = Join-Path $OpenJmlHome 'jdk/modules/java.base'
            $languageTypes = Join-Path $expandedBase 'org/jmlspecs/lang/internal/bigint.class'
            if (Test-Path -LiteralPath $languageTypes) {
                Invoke-Recorded -Name suporte-rac -Executable $jar -Arguments @('--create', '--file', 'build/jml-lang.jar', '-C', $expandedBase, 'org/jmlspecs/lang')
                $runtimePath += ';build/jml-lang.jar'
            }
            Invoke-Recorded -Name rac-compilacao -Executable $openjml -Arguments (@('--rac', '--rac-compile-to-java-assert', '-Werror', '-d', 'build/rac') + $common + $core)
            Invoke-Recorded -Name rac-harness -Executable $javac -Arguments @('--release', '21', '-encoding', 'UTF-8', '-Xlint:all', '-Werror', '-cp', $runtimePath, '-d', 'build/rac', 'tests/RestauranteTest.java', 'tests/ContratoNegativoTest.java')
            Invoke-Recorded -Name rac-testes -Executable $java -Arguments @('-ea', '-cp', $runtimePath, 'RestauranteTest')
            Invoke-Recorded -Name rac-contrato-negativo -Executable $java -Arguments @('-ea', '-cp', $runtimePath, 'ContratoNegativoTest')
        }
        if ($Modo -in @('Tudo', 'Contraprova')) {
            Invoke-Recorded -Name contraprova-esc -Executable $openjml -ExpectedFailure -Arguments @('--esc', '--timeout-method=30', '--release', '21', '-encoding', 'UTF-8', 'tests/negativos/ContratoIncorreto.java')
            Write-Host 'PASSOU: ESC rejeitou a implementacao intencionalmente incorreta.'
        }
    }
    Write-Host "CONCLUIDO: $Modo. Logs em build/logs."
} finally {
    try {
        [Console]::InputEncoding = $previousConsoleInputEncoding
        [Console]::OutputEncoding = $previousConsoleOutputEncoding
        $OutputEncoding = $previousPipelineEncoding
    } finally {
        Pop-Location
    }
}
