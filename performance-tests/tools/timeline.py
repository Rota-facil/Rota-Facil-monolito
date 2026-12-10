"""Summarize observed 30-second windows, not an estimate of crash capacity."""
import csv,json,sys,math
from datetime import datetime
from collections import defaultdict
from pathlib import Path
from summarize import percentile

def analyze(path):
    windows=defaultdict(lambda: defaultdict(list)); start=None
    for line in Path(path).open(encoding='utf-8-sig'):
        r=json.loads(line)
        if r.get('type')!='Point': continue
        d=r['data']; m=r['metric']; tags=d.get('tags',{})
        if tags.get('phase')!='experiment' and m!='vus': continue
        t=datetime.fromisoformat(d['time'].replace('Z','+00:00')).timestamp()
        if start is None: start=t
        windows[math.floor((t-start)/30)][m].append(d['value'])
    rows=[]
    for w,g in sorted(windows.items()):
        lat=g['http_req_duration']; fail=g['http_req_failed']; checks=g['checks']; vus=g['vus']
        p95=percentile(lat,.95);p99=percentile(lat,.99);f=sum(fail)/len(fail) if fail else None;c=sum(checks)/len(checks) if checks else None
        state='insufficient' if len(lat)<20 or f is None or c is None else ('violation' if p95>=500 or p99>=1000 or f>=.01 or c<=.99 else 'within')
        rows.append([datetime.fromtimestamp(start+w*30).astimezone().isoformat(),w*30,min(vus) if vus else '',max(vus) if vus else '',len(lat),p95,p99,f,c,state])
    return rows
if __name__=='__main__':
    p=Path(sys.argv[1]);out=p.with_suffix('.timeline.csv');rows=analyze(p)
    with out.open('w',newline='',encoding='utf-8') as f:
        w=csv.writer(f);w.writerow(['window_start','elapsed_s','vus_min','vus_max','samples','p95_ms','p99_ms','failure_rate','check_rate','state']);w.writerows(rows)
    print('First observed violating window:',next((r[0] for r in rows if r[-1]=='violation'),'not observed in sufficient samples'))
