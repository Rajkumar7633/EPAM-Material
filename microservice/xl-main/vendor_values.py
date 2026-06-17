import openpyxl
orig=openpyxl.load_workbook('Supply Mapping.xlsx', data_only=True).active
for i,row in enumerate(orig.iter_rows(min_row=3, values_only=True), start=3):
    vendor=row[3]
    if vendor and str(vendor).strip().upper() not in {'NA','N/A','NONE',''}:
        print(i, repr(vendor), row[7], row[23], row[24], row[25], row[26])
        if i>=120:
            break
