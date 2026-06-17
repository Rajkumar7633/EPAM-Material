import openpyxl
from openpyxl import load_workbook

source = 'Supply Mapping - Final All Data - Ready.xlsx'
target = 'Supply Mapping - Final All Data - Ready Clean.xlsx'

wb = load_workbook(source)
ws = wb.active
rows_to_delete = []
for row_idx in range(ws.max_row, 2, -1):
    values = [ws.cell(row=row_idx, column=col).value for col in range(1, ws.max_column + 1)]
    if all(v is None for v in values):
        rows_to_delete.append(row_idx)

for row_idx in rows_to_delete:
    ws.delete_rows(row_idx)

wb.save(target)
print('Saved cleaned workbook to', target)
