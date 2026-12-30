#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

mkdir -p .wrapped
python3 - << 'PY'
import pathlib, textwrap

files = [
    ("../database/Schema.sql", "Schema.sql"),
    ("../database/VerifyData.sql", "VerifyData.sql"),
    ("../database/docker-compose.yml", "docker-compose.yml"),
    ("../java/src/main/java/vn/sport/mis/service/DatSanService.java", "DatSanService.java"),
    ("../java/src/main/java/vn/sport/mis/service/HoaDonThanhToanService.java", "HoaDonThanhToanService.java"),
    ("../java/src/main/java/vn/sport/mis/security/DataScopeGuard.java", "DataScopeGuard.java"),
    ("../java/src/main/java/vn/sport/mis/service/DungCuService.java", "DungCuService.java"),
    ("../java/src/main/java/vn/sport/mis/service/OperationsAndReportService.java", "OperationsAndReportService.java"),
    ("../java/swing-desktop/src/main/java/vn/sport/desktop/views/MainFrame.java", "MainFrame.java"),
    ("../java/swing-desktop/src/main/java/vn/sport/desktop/charts/SportChartFactory.java", "SportChartFactory.java"),
    ("../java/swing-desktop/src/test/java/vn/sport/desktop/SportBusinessServiceTest.java", "SportBusinessServiceTest.java"),
    ("../csharp/SportCourtMIS.WinForms/Charts/ChartCanvasPanel.cs", "ChartCanvasPanel.cs"),
    ("../csharp/SportCourtMIS.WinForms/Components/PaginatedGridPanel.cs", "PaginatedGridPanel.cs"),
    ("../csharp/SportCourtMIS.WinForms/Dialogs/SportDialogs.cs", "SportDialogs.cs"),
]

for src, name in files:
    text = pathlib.Path(src).read_text(encoding="utf-8")
    out_lines = []
    for raw_line in text.splitlines():
        line = raw_line.expandtabs(4)
        if len(line) <= 72:
            out_lines.append(line)
        else:
            wrapped = textwrap.wrap(
                line,
                width=72,
                break_long_words=True,
                break_on_hyphens=False,
                replace_whitespace=False,
                drop_whitespace=False,
            )
            out_lines.extend(wrapped if wrapped else [""])
    pathlib.Path(".wrapped", name).write_text("\n".join(out_lines) + "\n", encoding="utf-8")
PY

latexmk -xelatex -interaction=nonstopmode -halt-on-error BaoCao_MIS_SanTheThao.tex
echo ">>> Đã xuất PDF thành công: $(pwd)/BaoCao_MIS_SanTheThao.pdf"
