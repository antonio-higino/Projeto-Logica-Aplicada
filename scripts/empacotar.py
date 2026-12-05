"""Compacta o núcleo e os entregáveis existentes. Não envia arquivos ao SIGAA."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import hashlib

root = Path(__file__).resolve().parent.parent
outputs = [root / 'entrega' / name for name in
           ['Planilha_com_Quantitativos.xlsx', 'Apresentacao.pptx', 'Apresentacao.pdf', 'Diagrama_de_Classes.pdf']]
required = [*outputs, root / 'docs/VERIFICACAO.md', root / 'docs/evidencias/esc.log']
missing = [str(p.relative_to(root)) for p in required if not p.is_file()]
if missing:
    raise SystemExit('Faltam arquivos para a entrega: ' + ', '.join(missing))

files = [root / p for p in ['README.md', 'MUDANCAS_JML.md', '.classpath', '.project', '.gitignore']]
for folder in ['src/br/ufrn/imd/modelo', 'src/br/ufrn/imd/dao', 'tests', 'scripts', 'docs', '.settings']:
    files.extend(p for p in (root / folder).rglob('*') if p.is_file() and '__pycache__' not in p.parts and p.suffix != '.pyc')
files.extend(outputs)
target = root / 'entrega/Entrega_Final_Restaurante_JML_Java21.zip'
with ZipFile(target, 'w', compression=ZIP_DEFLATED) as archive:
    for file in sorted(set(files)):
        archive.write(file, 'Restaurante-JML/' + file.relative_to(root).as_posix())
with ZipFile(target) as archive:
    if archive.testzip() is not None:
        raise SystemExit('Falha de integridade do ZIP')
digest = hashlib.sha256(target.read_bytes()).hexdigest()
target.with_suffix('.zip.sha256').write_text(digest + '  ' + target.name + '\n', encoding='ascii')
print(f'Criado: {target.name} ({target.stat().st_size} bytes, {len(set(files))} arquivos)')
print('SHA256: ' + digest)
