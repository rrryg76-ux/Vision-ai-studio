# Membuat ulang halaman untuk Android dan web dari src/editor.html
import pathlib
root=pathlib.Path(__file__).parent
body=(root/'src/editor.html').read_text(encoding='utf-8')
head='<!doctype html><html lang="id"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>body{margin:0}[hidden]{display:none!important}</style>'
(root/'android/app/src/main/assets/index.html').write_text(head+'</head><body>'+body+'</body></html>',encoding='utf-8')
pwa='<link rel="manifest" href="manifest.webmanifest"><meta name="theme-color" content="#070a14"><script>navigator.serviceWorker?.register("sw.js")</script>'
(root/'web/index.html').write_text(head+pwa+'</head><body>'+body+'</body></html>',encoding='utf-8')
