#!/usr/bin/env bash
# Verificação no Linux (Ubuntu 22.04) com OpenJML 21.0.25 e JDK 21.
# Uso: scripts/verificar.sh [java|demo|sintaxe|estatico|contraprova|dinamico|tudo]
# Variáveis: OPENJML (caminho do executável, padrão ~/openjml21/openjml)
#            EXCLUIR (métodos fora da seleção ESC, separados por vírgula)
set -u
MODO="${1:-tudo}"
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
cd "$RAIZ" || exit 1
OPENJML="${OPENJML:-$HOME/openjml21/openjml}"
OPENJML_HOME="$(dirname "$OPENJML")"
EXCLUIR="${EXCLUIR:-br.ufrn.imd.dao.FilaDaCozinha.listarPedidos}"
mkdir -p build/logs build/classes build/rac
CORE=$(find src/br/ufrn/imd/modelo src/br/ufrn/imd/dao -name '*.java' | sort)
COMUM=(--release 21 -encoding UTF-8 -sourcepath src)

passo() { echo; echo "[$1]"; }

java_ok() {
  command -v javac >/dev/null || { echo "ERRO: javac não encontrado (sudo apt install openjdk-21-jdk)"; exit 1; }
  javac -version 2>&1 | grep -q '^javac 21\.' || { echo "ERRO: use o JDK 21 no PATH"; exit 1; }
}

compilar_java() {
  passo javac
  javac --release 21 -encoding UTF-8 -Xlint:all -Werror -d build/classes $CORE \
    tests/RestauranteTest.java tests/EntradaInvalidaJavaTest.java tests/Demonstracao.java \
    2>&1 | tee build/logs/javac.log
  [ "${PIPESTATUS[0]}" -eq 0 ] || { echo "FALHOU: javac"; exit 1; }
}

sintaxe() {
  passo sintaxe
  "$OPENJML" --check --keys=ESC -Werror "${COMUM[@]}" $CORE 2>&1 | tee build/logs/sintaxe.log
  [ "${PIPESTATUS[0]}" -eq 0 ] || { echo "FALHOU: sintaxe"; exit 1; }
  echo "PASSOU: sintaxe JML sem avisos."
}

estatico() {
  passo estatico
  local metodos
  metodos=$(python3 - "$EXCLUIR" <<'PY'
import json, sys
excluir = set(filter(None, sys.argv[1].split(',')))
m = [x for x in json.load(open('docs/esc-metodos.json'))['metodos'] if x not in excluir]
print(','.join(m))
PY
)
  "$OPENJML" --esc --keys=ESC --progress --show-summary --method="$metodos" "${COMUM[@]}" $CORE 2>&1 \
    | tee build/logs/esc-completo-bruto.log | grep -v '^Skipping' | tee build/logs/esc.log
  if grep -q 'Invalid: *[1-9]' build/logs/esc.log; then echo "FALHOU: há métodos inválidos"; exit 1; fi
  echo "PASSOU: veja o Summary acima (Invalid: 0)."
}

dinamico() {
  passo dinamico-rac
  "$OPENJML" --rac --rac-compile-to-java-assert -Werror -d build/rac "${COMUM[@]}" $CORE 2>&1 | tee build/logs/rac-compilacao.log
  [ "${PIPESTATUS[0]}" -eq 0 ] || { echo "FALHOU: compilação RAC (modo experimental na 21.0.25)"; exit 1; }
  local cp="build/rac:$OPENJML_HOME/jmlruntime.jar"
  javac --release 21 -encoding UTF-8 -Xlint:all -Werror -cp "$cp" -d build/rac tests/RestauranteTest.java tests/ContratoNegativoTest.java \
    2>&1 | tee build/logs/rac-harness.log
  [ "${PIPESTATUS[0]}" -eq 0 ] || { echo "FALHOU: compilação dos testes RAC"; exit 1; }
  java -ea -cp "$cp" RestauranteTest 2>&1 | tee build/logs/rac-testes.log
  java -ea -cp "$cp" ContratoNegativoTest 2>&1 | tee build/logs/rac-contrato-negativo.log
}

contraprova() {
  passo contraprova-esc
  "$OPENJML" --esc --release 21 -encoding UTF-8 tests/negativos/ContratoIncorreto.java 2>&1 | tee build/logs/contraprova-esc.log
  if grep -qi 'Postcondition' build/logs/contraprova-esc.log; then
    echo "PASSOU: o ESC rejeitou a implementação intencionalmente incorreta."
  else
    echo "FALHOU: o ESC deveria rejeitar a pós-condição."; exit 1
  fi
}

case "$MODO" in
  java)  java_ok; compilar_java
         passo testes-java; java -ea -cp build/classes RestauranteTest 2>&1 | tee build/logs/testes-java.log
         passo entradas-invalidas; java -ea -cp build/classes EntradaInvalidaJavaTest 2>&1 | tee build/logs/entradas-invalidas-java.log ;;
  demo)  java_ok; compilar_java; passo demonstracao; java -ea -cp build/classes Demonstracao ;;
  sintaxe) sintaxe ;;
  estatico) estatico ;;
  dinamico) java_ok; dinamico ;;
  contraprova) contraprova ;;
  tudo)  java_ok; compilar_java
         java -ea -cp build/classes RestauranteTest 2>&1 | tee build/logs/testes-java.log
         sintaxe; estatico; contraprova ;;
  *) echo "Modo inválido: $MODO"; exit 2 ;;
esac
echo; echo "CONCLUÍDO: $MODO. Logs em build/logs."