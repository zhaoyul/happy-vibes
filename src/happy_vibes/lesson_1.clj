(ns happy-vibes.lesson-1
  ;; 第 1 课：第一个合成器（最小音色 + 音高控制）。
  (:require [overtone.live :refer :all] ))

(defsynth simple-sine
  "一个最小化的正弦波 synth。
  note: MIDI 音高（60 = 中央 C）
  amp:  线性音量（0.0 - 1.0）"
  [note 60 amp 0.2]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 0.4) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defn play-note!
  "立即播放一个音符（MIDI 音高）。"
  ([note] (play-note! note 0.2))
  ([note amp]
   (simple-sine note amp)))

(defn play-scale!
  "播放一条简单音阶（C 大调上行）。"
  []
  (let [m      (metronome 120)
        notes  [60 62 64 65 67 69 71 72]]
    (doseq [[beat note] (map-indexed vector notes)]
      (at (m beat) (simple-sine note 0.2)))))

(comment
  ;; 进入 REPL 后：
  ;; 1) 启动服务器（如果尚未启动）
  ;; (boot-external-server) 或者 (happy-vibes.lesson-0/boot-safe! 48000)

  ;; 2) 直接发声
  (play-note! 60)
  (play-note! 67 0.25)

  ;; 3) 播放简单音阶
  (play-scale!)

  ;; 4) 停止所有声音
  (stop))
