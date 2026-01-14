(ns happy-vibes.lesson-6
  "第 6 课: 鼓与节奏层(简易 kick/snare/hat).
  - kick：底鼓/大鼓，低频“咚”，负责节奏重心
  - snare：军鼓，中频“啪”，通常落在第 2、4 拍
  - hat：踩镲（Hi‑hat），高频“嘶”，用来填充节奏细节"
  (:use [overtone.live]))

(defsynth kick
  "低频下滑 + 短包络的踢鼓."
  [amp 0.9]
  (let [freq (line:kr 120 50 0.08)
        env  (env-gen (perc 0.001 0.18) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defsynth snare
  "噪声 + 轻微正弦的军鼓."
  [amp 0.35]
  (let [noise (white-noise)
        env   (env-gen (perc 0.005 0.22) :action FREE)
        tone  (sin-osc 200)]
    (out 0 (* amp env (+ (* 0.9 noise) (* 0.1 tone))))))

(defsynth hat
  "高频短噪声的踩镲."
  [amp 0.2]
  (let [noise (white-noise)
        env   (env-gen (perc 0.001 0.08) :action FREE)
        hp    (hpf noise 6000)]
    (out 0 (* amp env hp))))

(defn play-groove!
  "播放一个 1 小节 4/4 groove."
  []
  (let [m (metronome 110)]
    ;; kick 在 1 和 3
    (doseq [beat [0 2]]
      (at (m beat) (kick)))
    ;; snare 在 2 和 4
    (doseq [beat [1 3]]
      (at (m beat) (snare)))
    ;; hat 每个 1/2 拍
    (doseq [beat (range 0 4 0.5)]
      (at (m beat) (hat)))))

(defn loop-groove!
  "循环播放 groove, 返回停止函数."
  []
  (let [m (metronome 110)]
    (letfn [(schedule-bar [bar]
              (doseq [beat [0 2]]
                (at (m (+ (* bar 4) beat)) (kick)))
              (doseq [beat [1 3]]
                (at (m (+ (* bar 4) beat)) (snare)))
              (doseq [beat (range 0 4 0.5)]
                (at (m (+ (* bar 4) beat)) (hat)))
              (apply-at (m (+ (* (inc bar) 4)))
                        schedule-bar
                        [(inc bar)]))]
      (schedule-bar 0)
      (fn [] (stop)))))

(comment
  ;; 进入 REPL 后:
  ;; 1) 播放一个小节
  (play-groove!)

  ;; 2) 循环播放并停止
  (def stop-fn (loop-groove!))
  (Thread/sleep 4000)
  (stop-fn)

  ;; 3) 停止所有声音
  (stop))
