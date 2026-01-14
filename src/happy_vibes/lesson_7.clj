(ns happy-vibes.lesson-7
  "第 7 课: 效果器与混音基础(滤波/空间/声像)."
  (:use [overtone.live]))

(defsynth pad
  "一个简单的 pad, 便于听到效果变化."
  [note 60 amp 0.25]
  (let [freq (midicps note)
        env  (env-gen (adsr 0.02 0.2 0.7 0.5) :gate 1 :action FREE)
        sig  (* amp env (saw [freq (* freq 0.997)]))]
    (out 0 sig)))

(defsynth pad-with-fx
  "同一个 pad 加滤波 + 空间 + 声像."
  [note 60 amp 0.22 cutoff 1200 pan 0.0]
  (let [freq (midicps note)
        env  (env-gen (adsr 0.02 0.2 0.7 0.5) :gate 1 :action FREE)
        src  (* amp env (saw [freq (* freq 0.997)]))
        filt (lpf src cutoff)
        room (g-verb filt 40 3)
        sig  (pan2 room pan)]
    (out 0 sig)))

(defn play-pad!
  "播放一个不带效果的 pad, 返回 synth 实例. "
  [note]
  (pad note 0.25))

(defn play-pad-fx!
  "播放一个带效果的 pad, 返回 synth 实例. "
  [note]
  (pad-with-fx note 0.22 1200 0.0))

(defn sweep-filter!
  "对已有 synth 做滤波扫频. "
  [s]
  (doseq [cutoff [300 600 900 1400 2000 3200]]
    (ctl s :cutoff cutoff)
    (Thread/sleep 200)))

(defn pan-walk!
  "对已有 synth 做左右声像移动. "
  [s]
  (doseq [p [-0.8 -0.4 0.0 0.4 0.8 0.0]]
    (ctl s :pan p)
    (Thread/sleep 250)))

(comment
  ;; 进入 REPL 后:
  ;; 1) 基础 pad
  (def p (play-pad! 60))

  ;; 2) 带效果的 pad
  (def fx (play-pad-fx! 60))

  ;; 3) 对带效果的 pad 做滤波扫频
  (sweep-filter! fx)

  ;; 4) 声像左右移动
  (pan-walk! fx)

  ;; 5) 释放/停止
  (kill fx)
  (stop))
