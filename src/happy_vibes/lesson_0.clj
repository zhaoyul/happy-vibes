(ns happy-vibes.lesson-0
  ;; 第 0 课：环境准备与音频检查。
  (:use [overtone.live]))

(defn boot-default!
  "启动外部 scsynth，使用默认配置。"
  []
  (boot-external-server))

(defn boot-safe!
  "启动外部 scsynth，禁用输入并固定采样率，规避常见的采样率不一致问题。"
  ([] (boot-safe! 48000))
  ([sample-rate]
   ;; 需要显式端口时，沿用 Overtone 的随机端口策略。
   (boot-external-server
     (+ 2000 (rand-int 50000))
     {:max-input-bus 0
      :hw-sample-rate sample-rate})))

(defn ping!
  "发出短促测试音，确认声音输出正常。"
  []
  (demo 0.3 (sin-osc 440)))

(defn stop-all!
  "停止所有正在播放的 synth。"
  []
  (stop))

(defn shutdown!
  "关闭当前的音频服务器。"
  []
  (kill-server))

(comment
  ;; 进入 REPL 后，执行下面的步骤：
  ;; 1) 启动服务器（默认模式）
  (boot-default!)

  ;; 2) 如果出现输入/输出采样率不一致错误，改用安全模式：
  (boot-safe! 48000)

  ;; 3) 发声测试（短促 440Hz）
  (ping!)

  ;; 4) 查看服务器状态
  (server-status)

  ;; 5) 停止声音 / 关闭服务器
  (stop-all!)
  (shutdown!))
