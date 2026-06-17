with open(r'c:\Users\RajKumar5\Desktop\jAVA NOTES\GarbageCollection\pdf\main.py', 'r', encoding='utf-8', errors='replace') as f:
    content = f.read()

# Python code starts after "PYEOF'\n" at index 561, so at 568
start = 568
end = 229907
python_code = content[start:end]

out_path = r'c:\Users\RajKumar5\Desktop\jAVA NOTES\GarbageCollection\pdf\gen_pdf.py'
with open(out_path, 'w', encoding='utf-8') as f:
    f.write(python_code)

print(f'Written {len(python_code)} bytes to gen_pdf.py')
print('First line:', python_code.splitlines()[0])
print('Last line:', python_code.splitlines()[-1])
