"""Read-only checks on IIS scripts, GT Postea registrations and two probe snapshots."""
import argparse
from collections import Counter, defaultdict
from pathlib import Path
import json
import re

def scan_postea(java, proposals):
    # Only literal registrations are statically resolvable. Do not infer metadata
    # from expressions, nor allow an unchecked new registration.
    calls = re.findall(r'(ItemStack|Block)ReplacementManager\s*\.\s*addSimpleReplacement\s*\(\s*"([^"]+)"\s*,\s*([^,)]*)', java)
    keys = defaultdict(set)
    for kind, name, second in calls:
        keys[kind, name].add(second.strip() if second.strip().isdigit() else '*')
    errors = []
    for rule in proposals:
        key = rule['kind'], rule['id']
        meta = str(rule.get('meta', '*'))
        previous = keys[key]
        if previous and ('*' in previous or meta == '*' or meta in previous):
            errors.append(f'Postea conflict: {key} {meta}')
        previous.add(meta)
    return len(calls), errors

def scripts(root, registry):
    locations = defaultdict(list)
    dynamic = []
    for path in sorted(root.rglob('*.zs')):
        for line_num, line in enumerate(path.read_text(encoding='utf-8-sig').splitlines(),1):
            m = re.match(r'\s*(?:mods\.)?NEI\.hide\((.*)\)\s*;',line)
            if not m:
                continue
            loc = f'{path.name}:{line_num}'
            literal = re.fullmatch(r'<([^:<>]+:[^:<>]+)(?::(\*|\d+))?>',m[1].strip())
            if literal:
                locations[literal[1],literal[2] or '0'].append(loc)
            else:
                dynamic.append(loc)
    print('NEI.hide calls',sum(map(len,locations.values()))+len(dynamic),'dynamic',len(dynamic))
    for (name,meta), rows in locations.items():
        if len(rows)>1:
            print('Repeated literal',name,meta,rows)
        if name not in registry:
            print('Unresolved literal',name,meta,rows)

def classify(row):
    """Secondary diagnostic only. Default comparison always retains original output order."""
    parts = row.split('|')
    if len(parts) != 12 or parts[0] not in ('GT gt.recipe.centrifuge', 'GT gt.recipe.multicentrifuge'):
        return row
    if not parts[1].startswith('gendustry:HoneyComb@'):
        return row
    stacks = parts[2].rstrip(',').split(',')
    chances = parts[9].strip('[]').split(', ')
    if len(stacks) == len(chances) and all(s.endswith(':null') for s in stacks):
        parts[2] = repr(sorted(zip(stacks, chances)))
        parts[9] = ''
        return '|'.join(parts)
    return row


def snapshot(path):
    with path.open(encoding='utf-8') as f:
        rows = Counter(line.rstrip() for line in f)
    for prefix in ('ID ','NEI ','CRAFT ','GT '):
        size = sum(count for key,count in rows.items() if key.startswith(prefix))
        print(path,prefix,size)
        if not size:
            raise ValueError(f'Incomplete snapshot: {path} {prefix}')
    return rows

def main():
    parser = argparse.ArgumentParser(description=__doc__)
    for key in ('scripts','postea','before','after'):
        parser.add_argument(key,type=Path)
    parser.add_argument('--control', type=Path, help='Second pre-migration snapshot for diagnosing run-to-run variation')
    a = parser.parse_args()
    rules = json.loads(Path(__file__).with_name('migrations.json').read_text())
    n,errors = scan_postea(a.postea.read_text(encoding='utf-8'),rules)
    print('GT literal registrations',n,'IIS proposals',len(rules))
    if not n or errors:
        raise SystemExit(errors or 'No supported Postea registrations found')
    old = snapshot(a.before)
    new = snapshot(a.after)
    scripts(a.scripts,{key[3:] for key in new if key.startswith('ID ')})
    if a.control:
        control = snapshot(a.control)
        def grouped(rows):
            return Counter(classify(row) for row in rows.elements())
        first, second, candidate = map(grouped, (old, control, new))
        unexpected = (candidate - (first | second)) + ((first & second) - candidate)
        print('Differences outside control ranges after pairing comb outputs with chances:', sum(unexpected.values()))
        for key in sorted(unexpected)[:8]:
            print(key[:200])
    for label,delta in [('removed',old-new),('added',new-old)]:
        print(label,sum(delta.values()))
        for key in sorted(delta)[:8]:
            print(delta[key],key[:200])
    if old!=new or any(k.startswith('UNRESOLVED ') for k in new):
        raise SystemExit('Review differences or unresolved recipes before deployment')

if __name__ == '__main__':
    main()
