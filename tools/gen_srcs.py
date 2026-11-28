import glob, os
fs = [p.replace('\\', '/') for p in glob.glob(r'C:\mcbuild\src\**\*.java', recursive=True)]
with open(r'C:\mcbuild\srcs.txt', 'w', encoding='utf-8') as f:
    for p in fs:
        f.write('"' + p + '"\n')
print('sources', len(fs))
