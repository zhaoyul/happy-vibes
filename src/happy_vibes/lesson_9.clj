(ns happy-vibes.lesson-9
  "第 9 课: 录音导出(使用 Overtone 内置录音器)."
  (:use [overtone.live])
  (:require [clojure.java.io :as io]
            [overtone.studio.mixer :as mixer]))

(defn- ensure-parent!
  "确保输出目录存在, 返回规范路径. "
  [path]
  (let [f (io/file path)]
    (io/make-parents f)
    (.getPath f)))

(defn start-recording!
  "开始录音到 WAV 文件. "
  [path]
  (mixer/recording-start (ensure-parent! path)))

(defn stop-recording!
  "停止录音并返回文件路径. "
  []
  (mixer/recording-stop))

(defn recording?
  "是否正在录音. "
  []
  (mixer/recording?))

(defsynth demo-tone
  ;; 简单测试音, 用于录音演示.
  [note 60 dur 0.6 amp 0.25]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 dur) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defn play-demo!
  "播放一个短旋律, 便于录音测试. "
  []
  (let [m (metronome 100)
        notes [60 62 64 67 69 67 64 62]]
    (doseq [[beat note] (map-indexed vector notes)]
      (at (m beat) (demo-tone note 0.5 0.22)))))

(defn record-play!
  "开始录音 -> 触发播放 -> 等待 duration-ms -> 停止录音. "
  [path duration-ms play-fn]
  (start-recording! path)
  (play-fn)
  (Thread/sleep duration-ms)
  (stop-recording!))

(comment
  ;; 进入 REPL 后:
  ;; 1) 开始录音(会在开头产生约 1.5s 空白, 属于正常现象)
  (start-recording! "recordings/lesson-9.wav")

  ;; 2) 播放一段声音
  (play-demo!)
  (Thread/sleep 4000)

  ;; 3) 停止录音, 返回文件路径
  (stop-recording!)

  ;; 4) 录音状态
  (recording?)

  ;; 5) 一键录音演示
  (record-play! "recordings/lesson-9-auto.wav" 4500 play-demo!))
