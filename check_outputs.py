from pathlib import Path
from collections import Counter
root=Path(__file__).parent
values=list(map(int,(root/'list/int.data').read_text().split()))
expected=[x for x in values if x<0]
assert len(values)==100000
for kind in ('array','list'):
    for phase in ('before','after'):
        got=list(map(int,(root/f'list/Integer.selection.{kind}.{phase}.data').read_text().split()))
        assert Counter(got)==Counter(expected)
for kind in ('array','list','set','queue'):
    got=list(map(int,(root/f'list/Integer.sorted.{kind}.data').read_text().split()))
    assert got==sorted(set(values) if kind=='set' else values)
print('PASS: all selections and sorted files; selection=',len(expected))
