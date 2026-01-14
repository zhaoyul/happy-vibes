(ns happy-vibes.lesson-4
  "第 4 课: 最少乐理 + 音阶/和弦的编程表示."
  (:use [overtone.live]))


(def major-steps "大调音阶的全/半音程结构" [2 2 1 2 2 2 1])

(defn scale-notes
  "根据根音 + 步进列表生成 n 个八度的音阶(MIDI 音高). "
  [root steps octaves]
  (->> (cycle steps)
       (reductions + root)
       (take (inc (* octaves (count steps))))))

(def c-major
  "C 大调, 包含 2 个八度, 方便取和弦. "
  (scale-notes 60 major-steps 2))

(defn degree->note
  "将音阶的度数映射到具体音高(0-based). "
  [scale degree]
  (nth scale degree))

(defn triad
  "用 1-3-5 度数组成一个三和弦(返回 3 个音). "
  [scale degree]
  (mapv #(degree->note scale (+ degree %)) [0 2 4]))

(defsynth chord-tone
  "适合和弦的短音色: 轻柔, 自动结束."
  [note 60 dur 1.8 amp 0.35]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 dur) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defn play-chord!
  "同时播放一个和弦(notes 是 MIDI 音高列表). "
  ([notes] (play-chord! notes 1.8 0.35))
  ([notes dur amp]
   (doseq [n notes]
     (chord-tone n dur amp))))

(def progression
  "I - IV - V - I(用度数表示)"
  [0 3 4 0])

(defn play-progression!
  "按小节播放和弦进行. "
  []
  (let [m (metronome 90)]
    (doseq [[bar deg] (map-indexed vector progression)]
      (at (m (* 4 bar))
          (play-chord! (triad c-major deg) 2.2 0.35)))))

(comment
  ;; 进入 REPL 后:
  ;; 1) 看一下 C 大调音阶(MIDI 音高)
  c-major

  ;; 2) 取一个三和弦(I, IV, V)
  (triad c-major 0)
  (triad c-major 3)
  (triad c-major 4)

  ;; 3) 播放一个和弦
  (play-chord! (triad c-major 0))

  ;; 4) 播放 I-IV-V-I 进行
  (play-progression!)

  ;; 5) 停止所有声音
  (stop))
