(ns happy-vibes.lesson-2
  ;; 第 2 课：包络与声音形状（perc vs adsr）。
  (:use [overtone.live]))

(defsynth perc-sine
  ;; 短促打击型包络（自动结束）。
  [note 60 amp 0.2 attack 0.01 release 0.4]
  (let [freq (midicps note)
        env  (env-gen (perc attack release) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defsynth adsr-sine
  ;; 可持续的 ADSR 包络（需要 gate 释放）。
  [note 60 amp 0.2 gate 1 attack 0.01 decay 0.2 sustain 0.6 release 0.4]
  (let [freq (midicps note)
        env  (env-gen (adsr attack decay sustain release) :gate gate :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defn play-perc!
  "播放一个短促音符。"
  ([note] (play-perc! note 0.2))
  ([note amp]
   (perc-sine note amp)))

(defn play-adsr!
  "启动一个可持续音符，返回 synth 实例以便手动释放。"
  ([note] (play-adsr! note 0.2))
  ([note amp]
   (adsr-sine note amp)))

(comment
  ;; 进入 REPL 后：
  ;; 1) perc：短促、自然结束
  (play-perc! 60)
  (play-perc! 67 0.25)

  ;; 2) adsr：需要手动释放
  (def s (play-adsr! 60))
  ;; 保持 1 秒后释放
  (Thread/sleep 1000)
  (ctl s :gate 0)

  ;; 3) 改变包络形状
  (perc-sine :note 72 :attack 0.005 :release 0.8)
  (def s2 (adsr-sine :note 67 :attack 0.02 :decay 0.1 :sustain 0.7 :release 0.6))
  (Thread/sleep 800)
  (ctl s2 :gate 0)

  ;; 4) 停止所有声音
  (stop))
