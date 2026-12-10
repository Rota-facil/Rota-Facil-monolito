"""Summarize k6 JSON points locally; never print bodies, URLs or credentials."""
import json, sys, math, csv
from collections import defaultdict
from pathlib import Path

def percentile(values,p):
    return sorted(values)[max(0,math.ceil(len(values)*p)-1)] if values else ''

def summarize(path):
    groups=defaultdict(lambda: {'latency':[], 'failed':[], 'checks':[], 'requests':0})
    with open(path,encoding='utf-8-sig') as f:
        for line in f:
            row=json.loads(line)
            if row.get('type')!='Point': continue
            d=row['data']; tags=d.get('tags',{})
            if tags.get('phase')!='experiment': continue
            endpoint=tags.get('endpoint','unclassified'); g=groups[endpoint]; m=row['metric']; v=d['value']
            if m=='http_req_duration': g['latency'].append(v)
            elif m=='http_req_failed': g['failed'].append(v)
            elif m=='checks': g['checks'].append(v)
            elif m=='http_reqs': g['requests']+=v
    return [[name,g['requests'],len(g['latency']),percentile(g['latency'],.95),percentile(g['latency'],.99),sum(g['failed'])/len(g['failed']) if g['failed'] else '',sum(g['checks'])/len(g['checks']) if g['checks'] else ''] for name,g in sorted(groups.items())]
if __name__=='__main__':
    if len(sys.argv)!=2: raise SystemExit('Uso: python tools/summarize.py results/load.json')
    p=Path(sys.argv[1]); out=p.with_suffix('.csv'); rows=summarize(p)
    with out.open('w',newline='',encoding='utf-8') as f:
        w=csv.writer(f);w.writerow(['endpoint','requests','latency_samples','p95_ms','p99_ms','failure_rate','check_rate']);w.writerows(rows)
    print(f'{len(rows)} endpoints; arquivo: {out}')
