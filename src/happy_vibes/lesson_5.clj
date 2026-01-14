(ns happy-vibes.lesson-5
  "第 5 课: 用数据与函数生成旋律的变奏."
  (:use [overtone.live]))

(def major-steps [2 2 1 2 2 2 1])

(defn scale-notes
  "根据根音 + 步进列表生成 n 个八度的音阶(MIDI 音高). "
  [root steps octaves]
  (->> (cycle steps)
       (reductions + root)
       (take (inc (* octaves (count steps))))))

(def c-major
  (scale-notes 60 major-steps 2))

(defn wrap-degree
  "将度数包裹到音阶范围内. "
  [scale degree]
  (let [n (count scale)]
    (mod degree n)))

(defn degree->note
  "将音阶度数映射为具体音高(MIDI). "
  [scale degree]
  (nth scale (wrap-degree scale degree)))

(defsynth lead-tone
  "简单旋律音色, dur 用来控制包络长度."
  [note 60 dur 0.6 amp 0.2]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 dur) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(def motif
  "旋律动机: [degree duration], duration 以拍为单位."
  [[0 1] [2 1] [4 1] [2 1] [1 1] [0 2]])

(defn transpose-motif
  "整体移调: degree 加上偏移量. "
  [motif offset]
  (mapv (fn [[deg dur]] [(+ deg offset) dur]) motif))

(defn invert-motif
  "围绕 pivot 反向: d' = pivot - (d - pivot). "
  [motif pivot]
  (mapv (fn [[deg dur]] [(+ pivot (- pivot deg)) dur]) motif))

(defn retrograde
  "倒序播放动机. "
  [motif]
  (vec (reverse motif)))

(defn rotate-motif
  "循环位移动机. "
  [motif n]
  (->> (cycle motif) (drop n) (take (count motif)) vec))

(defn schedule-melody!
  "按 [degree duration] 序列调度旋律. "
  [scale degree-durs bpm]
  (let [m     (metronome bpm)
        beats (reductions + 0 (map second degree-durs))]
    (doseq [[[deg dur] beat] (map vector degree-durs beats)]
      (at (m beat)
        (lead-tone (degree->note scale deg) dur 0.22)))))

(defn random-walk
  "生成一段随机游走的度数序列. "
  [start steps max-degree]
  (loop [deg start
         remaining steps
         acc [start]]
    (if (zero? remaining)
      acc
      (let [step (rand-nth [-2 -1 0 1 2])
            next-deg (-> (+ deg step)
                         (max 0)
                         (min max-degree))]
        (recur next-deg (dec remaining) (conj acc next-deg))))))

(defn random-motif
  "生成随机游走的动机, 每个音符 1 拍. "
  [start steps max-degree]
  (mapv (fn [d] [d 1]) (random-walk start steps max-degree)))

(comment
  ;; 进入 REPL 后:
  ;; 1) 原始动机
  (schedule-melody! c-major motif 110)

  ;; 2) 移调 / 反向 / 倒序 / 位移
  (schedule-melody! c-major (transpose-motif motif 2) 110)
  (schedule-melody! c-major (invert-motif motif 2) 110)
  (schedule-melody! c-major (retrograde motif) 110)
  (schedule-melody! c-major (rotate-motif motif 2) 110)

  ;; 3) 随机游走
  (schedule-melody! c-major (random-motif 3 7 13) 110)

  ;; 4) 停止所有声音
  (stop))
