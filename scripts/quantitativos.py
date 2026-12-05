"""Conta somente o núcleo modelo/dao. Requer Python 3, sem pacotes externos."""
from pathlib import Path
import csv
import json
import re

ROOT = Path(__file__).resolve().parent.parent
ANNOTATION = re.compile(r'/\*@([\s\S]*?)@\*/|//(?:\+[A-Za-z][A-Za-z0-9_]*)?@([^\n]*)')
COMMENTS = re.compile(r'/\*[\s\S]*?\*/|//[^\n]*')
METHOD = re.compile(r'^\s*(?:public|protected|private)\s+(?:(?:final|static|default|synchronized|abstract)\s+)*(?:[\w<>\[\]]+\s+)?(\w+)\s*\([^;{}]*\)\s*(?:\{|;)', re.MULTILINE)


def analyze(source):
    annotations = '\n'.join(m.group(1) or m.group(2) for m in ANNOTATION.finditer(source))
    masked = COMMENTS.sub(lambda m: re.sub(r'[^\n]', ' ', m.group()), source)
    declaration = re.search(r'public\s+(?:final\s+|abstract\s+)?(class|interface)\s+(\w+)', masked)
    methods = []
    for method in METHOD.finditer(masked):
        # O bloco imediatamente anterior mais as anotações inline da assinatura.
        start = source.rfind('}', 0, method.start()) + 1
        fragment = source[start:method.end()]
        if ANNOTATION.search(fragment):
            methods.append(method.group(1))
    if declaration.group(1) == 'interface':
        # Métodos de interface são public mesmo sem o modificador escrito.
        for method in re.finditer(r'^\s*(?:long|double|boolean|int|String)\s+(\w+)\([^;{}]*\)\s*;', masked, re.MULTILINE):
            if method.group(1) not in methods:
                methods.append(method.group(1))
    counts = {key: len(re.findall(r'\b' + key + r'\b', annotations)) for key in
              ['invariant', 'initially', 'constraint', 'requires', 'ensures', 'helper',
               'normal_behavior', 'exceptional_behavior', 'signals_only', 'also', 'assert', 'represents']}
    counts['assigns'] = len(re.findall(r'\b(?:assigns|assignable)\b', annotations))
    counts['pure'] = len(re.findall(r'\b(?:pure|spec_pure|strictly_pure|no_state)\b', annotations))
    counts['forall'] = annotations.count('\\forall')
    counts['exists'] = annotations.count('\\exists')
    counts['loops'] = len(re.findall(r'\bdecreases\b', annotations))
    return {'nome': declaration.group(2), 'tipo': declaration.group(1),
            'abstrata': bool(re.search(r'abstract\s+class', masked)),
            'subclasse': bool(re.search(r'\bextends\b', masked)),
            'implementa_interface': bool(re.search(r'\bimplements\b', masked)),
            'metodos_anotados': methods, 'contagens': counts}


def main():
    paths = sorted([*ROOT.glob('src/br/ufrn/imd/modelo/*.java'), *ROOT.glob('src/br/ufrn/imd/dao/*.java')])
    details = [dict(arquivo=p.relative_to(ROOT).as_posix(), **analyze(p.read_text(encoding='utf-8'))) for p in paths]
    totals = {k: sum(d['contagens'][k] for d in details) for k in details[0]['contagens']}
    summary = {'unidades_com_jml': len(details),
               'classes_com_jml': sum(d['tipo'] == 'class' for d in details),
               'metodos_com_jml': sum(len(d['metodos_anotados']) for d in details),
               'subclasses_com_jml': sum(d['subclasse'] for d in details),
               'interfaces_e_abstratas': sum(d['tipo'] == 'interface' or d['abstrata'] for d in details),
               'implementam_interface': sum(d['implementa_interface'] for d in details), **totals}
    values = ['Total', summary['classes_com_jml'], summary['metodos_com_jml'],
              summary['subclasses_com_jml'], summary['interfaces_e_abstratas'], summary['implementam_interface']]
    values += [summary[k] for k in ['invariant','initially','constraint','requires','ensures','assigns','pure','helper',
                                   'normal_behavior','exceptional_behavior','signals_only','also','forall','exists','assert','loops','represents']]
    result = {'escopo': 'src/br/ufrn/imd/modelo e src/br/ufrn/imd/dao',
              'criterio': 'Ocorrências explícitas no núcleo. Classes exclui interface e inclui Item abstrata. Construtores e métodos abstratos incluídos. pure inclui spec_pure. loop_writes condicionado a ESC permanece anotação do núcleo.',
              'resumo': summary, 'linha_planilha': values, 'arquivos': details}
    out = ROOT / 'docs/quantitativos.json'
    out.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    with (ROOT / 'docs/quantitativos.csv').open('w', encoding='utf-8-sig', newline='') as stream:
        writer = csv.writer(stream, delimiter=';')
        writer.writerow(['Arquivo', 'Unidade', 'Métodos anotados', *totals])
        for d in details:
            writer.writerow([d['arquivo'], d['nome'], len(d['metodos_anotados']), *d['contagens'].values()])
    print(json.dumps(summary, ensure_ascii=False))


if __name__ == '__main__':
    main()
