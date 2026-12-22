# Uji nyata: suara sintetis bahasa Indonesia -> video -> tombol Subtitle otomatis.
import functools, http.server, subprocess, threading, time
from playwright.sync_api import sync_playwright
subprocess.run(['espeak-ng','-v','id','-s','130','-w','/tmp/s.wav','Selamat pagi. Hari ini kita belajar mengedit video.'],check=True)
subprocess.run('ffmpeg -loglevel error -y -f lavfi -i color=navy:s=360x640:r=30 -i /tmp/s.wav -shortest -c:v libvpx -c:a libopus /tmp/s.webm',shell=True,check=True)
H=functools.partial(http.server.SimpleHTTPRequestHandler,directory='android/app/src/main/assets')
srv=http.server.ThreadingHTTPServer(('127.0.0.1',8000),H); threading.Thread(target=srv.serve_forever,daemon=True).start()
with sync_playwright() as p:
    pg=p.chromium.launch().new_page(); pg.goto('http://127.0.0.1:8000/index.html')
    pg.set_input_files('#file','/tmp/s.webm'); pg.wait_for_function('S.clips.length==1')
    pg.click('[data-t=text]'); pg.click('#asr',timeout=30000); t=time.time()
    pg.wait_for_function('!document.getElementById("asr").disabled',timeout=600000)
    text=' | '.join(x['text'] for x in pg.evaluate('S.texts'))
    print(f'::notice title=Hasil subtitle::{time.time()-t:.0f} dtk. {pg.inner_text("#msg")} TEKS: {text}')
    if not text: raise SystemExit('::error::Subtitle kosong')
