(ns happy-vibes.lesson-10
  ;; 第 10 课: 实时演奏与控制(MIDI 事件)。
  (:use [overtone.live]))

(defsynth midi-voice
  ;; 可持续的音色, 用于按键按下/抬起。
  [note 60 amp 0.2 gate 1]
  (let [freq (midicps note)
        env  (env-gen (adsr 0.01 0.2 0.7 0.4) :gate gate :action FREE)]
    (out 0 (* amp env (saw freq)))))

(defonce active-notes (atom {}))

(defn- velocity->amp
  [velocity]
  (let [v (double (or velocity 80))]
    (-> (/ v 127.0) (* 0.35) (max 0.05))))

(defn handle-note-on
  "处理 MIDI note-on 事件。"
  [{:keys [note velocity]}]
  (when note
    (let [amp (velocity->amp velocity)
          s   (midi-voice note amp 1)]
      (swap! active-notes assoc note s))))

(defn handle-note-off
  "处理 MIDI note-off 事件。"
  [{:keys [note velocity]}]
  (when note
    (when-let [s (get @active-notes note)]
      (ctl s :gate 0)
      (swap! active-notes dissoc note))))

(defn start-midi!
  "注册 MIDI 事件处理器。"
  []
  (on-event [:midi :note-on] handle-note-on ::midi-note-on)
  (on-event [:midi :note-off] handle-note-off ::midi-note-off))

(defn stop-midi!
  "移除 MIDI 事件处理器并清理当前音符。"
  []
  (remove-event-handler ::midi-note-on)
  (remove-event-handler ::midi-note-off)
  (doseq [[_ s] @active-notes]
    (ctl s :gate 0))
  (reset! active-notes {}))

(defn list-midi-devices
  "查看当前连接的 MIDI 设备。"
  []
  (midi-connected-devices))

(defn simulate-note!
  "在没有 MIDI 键盘时, 用 REPL 模拟按下/松开。"
  [note ms]
  (handle-note-on {:note note :velocity 100})
  (Thread/sleep ms)
  (handle-note-off {:note note}))

(comment
  ;; 进入 REPL 后:
  ;; 1) 查看 MIDI 设备
  (list-midi-devices)

  ;; 2) 启动 MIDI 监听
  (start-midi!)

  ;; 3) 如果没有 MIDI 键盘, 用模拟方式测试
  (simulate-note! 60 600)

  ;; 4) 停止监听
  (stop-midi!))
