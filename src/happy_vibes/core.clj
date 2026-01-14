(ns happy-vibes.core
  ;; 引入 Overtone 的 live API：合成器定义、调度、音频服务器等。
  (:use [overtone.live]))

(defsynth simple-tone
  ;; 最小化的正弦波音色。
  ;; note: MIDI 音高（60 = 中央 C）
  ;; dur:  包络释放时间（秒）
  ;; amp:  线性音量（0.0 - 1.0）
  [note 60 dur 0.4 amp 0.2]
  (let [freq (midicps note)
        ;; 短促的打击型包络，避免爆音并限制延音。
        env (env-gen (perc 0.01 dur) :action FREE)]
    ;; 输出到总线 0（默认立体声），包络结束后释放该 synth。
    (out 0 (* amp env (sin-osc freq)))))

(def simple-melody
  ;; 一个极短的上行再下行音阶片段（MIDI 音高）。
  [60 62 64 65 67 65 64 62])

(defn play-simple []
  ;; 使用 120 BPM 的节拍器排程整段旋律。
  (let [m (metronome 120)]
    (doseq [[beat note] (map-indexed vector simple-melody)]
      ;; 利用节拍器将每个音安排到对应拍点。
      (at (m beat) (simple-tone note)))))

;; 直接触发一次播放。
(comment
  (play-simple))
