(ns happy-vibes.lesson-3
  ;; 第 3 课: 节奏与调度(metronome / at / apply-at).
  (:use [overtone.live]))

(defsynth click
  ;; 简单" 节拍点击" 音色, 用于节奏测试.
  [note 84 amp 0.2]
  (let [freq (midicps note)
        env  (env-gen (perc 0.001 0.08) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defn play-bar!
  "播放一小节 4/4: 第 1 拍高音, 其余为低音. "
  []
  (let [m     (metronome 120)
        beats [0 1 2 3]]
    (doseq [beat beats]
      (at (m beat)
        (click (if (zero? beat) 84 72) 0.2)))))

(defn loop-bar!
  "循环播放 4/4 节拍, 返回停止函数. "
  []
  (let [m (metronome 120)]
    (letfn [(schedule-bar [bar]
              (doseq [beat (range 4)]
                (at (m (+ (* bar 4) beat))
                    (click (if (zero? beat) 84 72) 0.2)))
              (apply-at (m (+ (* (inc bar) 4)))
                        schedule-bar
                        [(inc bar)]))]
      (schedule-bar 0)
      ;; 返回一个停止函数, 调用后停止所有声音.
      (fn [] (stop)))))

(defn change-tempo!
  "在播放中改变节拍器速度(BPM). "
  [m new-bpm]
  (m new-bpm))

(comment
  ;; 进入 REPL 后:
  ;; 1) 播放一小节
  (play-bar!)

  ;; 2) 循环播放并在稍后停止
  (def stop-fn (loop-bar!))
  (Thread/sleep 2000)
  (stop-fn)

  ;; 3) 手动调度三个音(非循环)
  (let [m (metronome 100)]
    (at (m 0) (click 84 0.2))
    (at (m 0.5) (click 76 0.2))
    (at (m 1) (click 79 0.2)))

  ;; 4) 用 apply-at 做递归调度
  (let [m (metronome 90)]
    (letfn [(ticker [beat]
              (at (m beat) (click 84 0.2))
              (apply-at (m (inc beat)) ticker [(inc beat)]))]
      (ticker 0)))

  ;; 5) 停止所有声音
  (stop))
