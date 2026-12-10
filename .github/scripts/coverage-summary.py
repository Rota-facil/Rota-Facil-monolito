"""Render module coverage without imposing a minimum percentage."""

from pathlib import Path
import xml.etree.ElementTree as ET


def percentage(counter):
    if counter is None:
        return "—"
    covered = int(counter.get("covered", "0"))
    total = covered + int(counter.get("missed", "0"))
    return f"{100 * covered / total:.1f}%" if total else "—"


reports = sorted(Path(".").glob("*/target/site/jacoco/jacoco.xml"))
print("## Cobertura dos testes unitários\n")
if reports:
    print("| Módulo | Linhas | Instruções | Ramificações |")
    print("| --- | ---: | ---: | ---: |")
    for report in reports:
        root = ET.parse(report).getroot()
        counters = {counter.get("type"): counter for counter in root.findall("counter")}
        values = [percentage(counters.get(kind)) for kind in ("LINE", "INSTRUCTION", "BRANCH")]
        print(f"| {report.parts[0]} | {' | '.join(values)} |")
else:
    print("Nenhum relatório de cobertura foi gerado nesta execução.")

print("\nSem percentual mínimo de cobertura. Falhas de testes são indicadas na etapa de execução.")
print("\nBaixe o artefato `testes-e-cobertura` e abra `<módulo>/target/site/jacoco/index.html` para os detalhes.")
