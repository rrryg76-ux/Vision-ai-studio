#!/usr/bin/env bash
# Mengunduh Transformers.js (Apache-2.0) dan model Whisper base (MIT) ke dalam aset APK.
set -euo pipefail
A="$PWD/android/app/src/main/assets"
T="$(mktemp -d)"
(cd "$T" && npm init -y >/dev/null && npm install --no-audit --no-fund @huggingface/transformers@3.7.5)
mkdir -p "$A/vendor" "$A/models/whisper/onnx"
cp "$T/node_modules/@huggingface/transformers/dist/transformers.min.js" "$A/vendor/"
cp "$T"/node_modules/onnxruntime-web/dist/ort-wasm-simd-threaded.jsep.{mjs,wasm} "$A/vendor/"
B=https://huggingface.co/Xenova/whisper-base/resolve/main
for f in config.json generation_config.json preprocessor_config.json tokenizer.json tokenizer_config.json \
         onnx/encoder_model_quantized.onnx onnx/decoder_model_merged_quantized.onnx; do
  curl -fsSL --retry 3 -o "$A/models/whisper/$f" "$B/$f"
done
du -sh "$A"
