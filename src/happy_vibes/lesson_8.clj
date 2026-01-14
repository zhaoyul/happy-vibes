(ns happy-vibes.lesson-8
  ;; 第 8 课: 结构与编排(分段: intro / A / B / ending)。
  (:use [overtone.live]))

(def beats-per-bar 4)

(defsynth kick
  [amp 0.9]
  (let [freq (line:kr 120 50 0.08)
        env  (env-gen (perc 0.001 0.18) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defsynth snare
  [amp 0.35]
  (let [noise (white-noise)
        env   (env-gen (perc 0.005 0.22) :action FREE)
        tone  (sin-osc 200)]
    (out 0 (* amp env (+ (* 0.9 noise) (* 0.1 tone))))))

(defsynth hat
  [amp 0.2]
  (let [noise (white-noise)
        env   (env-gen (perc 0.001 0.08) :action FREE)
        hp    (hpf noise 6000)]
    (out 0 (* amp env hp))))

(defsynth bass
  [note 36 amp 0.3 dur 0.6]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 dur) :action FREE)
        sig  (lpf (saw freq) 200)]
    (out 0 (* amp env sig))))

(defsynth lead
  [note 60 amp 0.2 dur 0.4]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 dur) :action FREE)]
    (out 0 (* amp env (pulse freq 0.5)))))

(def bassline
  ;; 每拍一个音, 用于 A 段。
  [36 36 38 36])

(def lead-phrase
  ;; [beat-offset note dur]，用于 B 段。
  [[0   60 0.4]
   [0.5 62 0.4]
   [1   64 0.4]
   [1.5 62 0.4]
   [2   67 0.6]
   [3   64 0.6]])

(defn- bar-start
  [bar]
  (* bar beats-per-bar))

(defn schedule-drums!
  "在指定小节安排鼓。"
  [m bar]
  (doseq [beat [0 2]]
    (at (m (+ (bar-start bar) beat)) (kick)))
  (doseq [beat [1 3]]
    (at (m (+ (bar-start bar) beat)) (snare)))
  (doseq [beat (range 0 4 0.5)]
    (at (m (+ (bar-start bar) beat)) (hat))))

(defn schedule-hat-only!
  "只安排踩镲。"
  [m bar]
  (doseq [beat (range 0 4 0.5)]
    (at (m (+ (bar-start bar) beat)) (hat))))

(defn schedule-bass!
  "在指定小节安排低音。"
  [m bar]
  (doseq [[beat note] (map-indexed vector bassline)]
    (at (m (+ (bar-start bar) beat))
        (bass note 0.3 0.6))))

(defn schedule-lead!
  "在指定小节安排旋律。"
  [m bar]
  (doseq [[beat note dur] lead-phrase]
    (at (m (+ (bar-start bar) beat))
        (lead note 0.22 dur))))

(defn schedule-section!
  "在 [start-bar, start-bar+bars) 范围内安排某个段落。"
  [m start-bar bars {:keys [drums? hat-only? bass? lead?]}]
  (doseq [bar (range start-bar (+ start-bar bars))]
    (when drums?    (schedule-drums! m bar))
    (when hat-only? (schedule-hat-only! m bar))
    (when bass?     (schedule-bass! m bar))
    (when lead?     (schedule-lead! m bar))))

(def default-plan
  ;; 用数据描述结构: 每段包含 bar 数与轨道开关。
  [{:name :intro  :bars 2 :hat-only? true}
   {:name :a      :bars 4 :drums? true :bass? true}
   {:name :b      :bars 4 :drums? true :bass? true :lead? true}
   {:name :ending :bars 2 :drums? true}])

(defn schedule-plan!
  "根据计划表安排完整歌曲。"
  [m plan]
  (loop [sections plan
         start-bar 0]
    (when-let [{:keys [bars] :as section} (first sections)]
      (schedule-section! m start-bar bars section)
      (recur (rest sections) (+ start-bar bars)))))

(defn play-song-with-plan!
  "按给定 plan 播放，返回停止函数。"
  ([plan] (play-song-with-plan! 100 plan))
  ([bpm plan]
   (let [m (metronome bpm)]
     (schedule-plan! m plan)
     (fn [] (stop)))))

(defn play-song!
  "播放默认编排: intro(2) -> A(4) -> B(4) -> ending(2)。"
  []
  (play-song-with-plan! 100 default-plan))

(comment
  ;; 进入 REPL 后:
  (def stop-fn (play-song!))
  ;; 自定义编排
  (def stop-fn-2
    (play-song-with-plan!
      96
      [{:name :intro :bars 1 :hat-only? true}
       {:name :a     :bars 2 :drums? true :bass? true}
       {:name :b     :bars 2 :drums? true :bass? true :lead? true}
       {:name :out   :bars 1 :drums? true}]))
  ;; 停止所有声音
  (stop-fn)
  (stop-fn-2))
