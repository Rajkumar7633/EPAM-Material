from openpyxl import load_workbook
from openpyxl.utils import get_column_letter
from reportlab.lib.pagesizes import A4
from reportlab.pdfgen import canvas
import textwrap
import os

# Filenames
SRC_XLSX = "Supply Mapping.xlsx"
INPUT_XLSX = "Supply Mapping - Final All Data - Ready Clean.xlsx"
OUTPUT_XLSX = "Supply Mapping - Final All Data - Final.xlsx"
OUTPUT_PDF = "Supply Mapping - Final All Data - Final.pdf"

# Helpers

def find_header_map(ws):
    headers = {}
    for col in range(1, ws.max_column + 1):
        v = ws.cell(1, col).value
        if v is None:
            continue
        headers[str(v).strip()] = col
    return headers


def is_date_header(hdr):
    if hdr is None:
        return False
    s = hdr.lower()
    return "date" in s or "doj" in s


def apply_date_format_and_reconcile():
    applied = 0
    fixed_cells = 0

    # Load input workbook
    if not os.path.exists(INPUT_XLSX):
        print(f"Input workbook not found: {INPUT_XLSX}")
        return

    wb_t = load_workbook(INPUT_XLSX)
    ws_t = wb_t.active
    headers_t = find_header_map(ws_t)

    # Identify date columns in target
    date_cols = [col for hdr, col in headers_t.items() if is_date_header(hdr)]

    # Apply number_format to date columns
    for col in date_cols:
        for row in range(2, ws_t.max_row + 1):
            cell = ws_t.cell(row, col)
            if cell.value is not None:
                try:
                    cell.number_format = 'MM-DD-YY'
                    applied += 1
                except Exception:
                    pass

    # Attempt reconcile from source workbook if available
    if os.path.exists(SRC_XLSX):
        wb_s = load_workbook(SRC_XLSX, data_only=True)
        ws_s = wb_s.active
        headers_s = find_header_map(ws_s)

        # Build map from S.No -> row index for source
        sno_key = None
        for k in headers_s:
            if k.strip().lower().startswith("s.no") or k.strip().lower().startswith("sno") or k.strip().lower().startswith("s no"):
                sno_key = k
                break
        if sno_key is None:
            print("Could not find S.No header in source workbook; skipping reconciliation.")
        else:
            sno_col_s = headers_s[sno_key]
            src_map = {}
            for r in range(2, ws_s.max_row + 1):
                val = ws_s.cell(r, sno_col_s).value
                if val is None:
                    continue
                src_map[str(val).strip()] = r

            # Find S.No col in target
            sno_key_t = None
            for k in headers_t:
                if k.strip().lower().startswith("s.no") or k.strip().lower().startswith("sno") or k.strip().lower().startswith("s no"):
                    sno_key_t = k
                    break
            if sno_key_t is None:
                print("Could not find S.No header in target workbook; skipping reconciliation.")
            else:
                sno_col_t = headers_t[sno_key_t]
                # For each row in target, if a cell is empty but source has value, copy it
                for r in range(2, ws_t.max_row + 1):
                    sno_val = ws_t.cell(r, sno_col_t).value
                    if sno_val is None:
                        continue
                    sno_str = str(sno_val).strip()
                    if sno_str not in src_map:
                        continue
                    src_r = src_map[sno_str]
                    # For all headers present in both, copy missing values
                    for hdr, col_t in headers_t.items():
                        col_s = headers_s.get(hdr)
                        if not col_s:
                            continue
                        tcell = ws_t.cell(r, col_t)
                        scell = ws_s.cell(src_r, col_s)
                        if (tcell.value is None or (isinstance(tcell.value, str) and tcell.value.strip()=="")) and (scell.value is not None and str(scell.value).strip()!=""):
                            tcell.value = scell.value
                            fixed_cells += 1
    else:
        print("Source workbook not found; reconciliation skipped.")

    # Save output workbook
    wb_t.save(OUTPUT_XLSX)

    print(f"Applied date number_format to {applied} cells.")
    print(f"Reconciled and filled {fixed_cells} empty cells from source (if available).")
    print(f"Saved: {OUTPUT_XLSX}")

    # Generate a simple PDF snapshot (text-based) using reportlab
    try:
        c = canvas.Canvas(OUTPUT_PDF, pagesize=A4)
        width, height = A4
        x_margin = 40
        y = height - 40
        line_height = 12
        max_width = width - 2 * x_margin
        cols = []
        # Use headers_t ordered by column
        ordered = sorted(headers_t.items(), key=lambda it: it[1])
        cols = [h for h, idx in ordered]
        header_line = " | ".join(cols)
        c.setFont("Helvetica-Bold", 8)
        c.drawString(x_margin, y, header_line[:2000])
        y -= line_height
        c.setFont("Helvetica", 8)
        for r in range(2, ws_t.max_row + 1):
            row_vals = []
            for h, idx in ordered:
                v = ws_t.cell(r, idx).value
                if v is None:
                    row_vals.append("")
                else:
                    row_vals.append(str(v))
            line = " | ".join(row_vals)
            # wrap long lines
            wrapped = textwrap.wrap(line, 200)
            for part in wrapped:
                if y < 40:
                    c.showPage()
                    y = height - 40
                    c.setFont("Helvetica", 8)
                c.drawString(x_margin, y, part)
                y -= line_height
        c.save()
        print(f"Saved PDF: {OUTPUT_PDF}")
    except Exception as e:
        print("PDF generation failed:", e)


if __name__ == '__main__':
    apply_date_format_and_reconcile()
