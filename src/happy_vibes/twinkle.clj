(ns happy-vibes.twinkle
  ;; "Twinkle, Twinkle, Little Star" in MIDI note numbers.
  (:use [overtone.live])
  (:require [overtone.inst.sampled-piano :refer [sampled-piano]]))

(defsynth bell-tone
  ;; Brighter lead sound for the melody.
  [note 60 dur 0.45 amp 0.22]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 dur) :action FREE)
        src  (+ (sin-osc freq)
                (* 0.4 (sin-osc (* 2 freq))))
        sig  (lpf src 4000)]
    (out 0 (* amp env sig))))

(defsynth bass-tone
  ;; Simple bass, low-passed saw.
  [note 36 dur 0.6 amp 0.18]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 dur) :action FREE)
        src  (lpf (saw freq) 200)]
    (out 0 (* amp env src))))

(defsynth metro-click
  ;; Metronome click with accent on downbeat.
  [note 84 amp 0.2]
  (let [freq (midicps note)
        env  (env-gen (perc 0.001 0.06) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defsynth simple-tone
  ;; Soft sine tone, kept for comparison or layering.
  [note 60 dur 0.4 amp 0.22]
  (let [freq (midicps note)
        env  (env-gen (perc 0.01 dur) :action FREE)]
    (out 0 (* amp env (sin-osc freq)))))

(defsynth violin-tone
  ;; Simple "violin-like" synth: saw + vibrato + low-pass.
  [note 60 dur 0.8 amp 0.18 vib-rate 5 vib-depth 0.003]
  (let [freq (midicps note)
        vib  (+ 1 (* vib-depth (sin-osc:kr vib-rate)))
        gate (line:kr 1 0 dur)
        env  (env-gen (adsr 0.02 0.15 0.8 0.3) :gate gate :action FREE)
        src  (mix (saw [(* freq vib) (* freq 0.997 vib)]))
        sig  (lpf src 3000)]
    (out 0 (* amp env sig))))

(def twinkle-melody
  ;; Each item is [midi-note duration-in-beats].
  [[60 1] [60 1] [67 1] [67 1] [69 1] [69 1] [67 2]
   [65 1] [65 1] [64 1] [64 1] [62 1] [62 1] [60 2]
   [67 1] [67 1] [65 1] [65 1] [64 1] [64 1] [62 2]
   [67 1] [67 1] [65 1] [65 1] [64 1] [64 1] [62 2]
   [60 1] [60 1] [67 1] [67 1] [69 1] [69 1] [67 2]
   [65 1] [65 1] [64 1] [64 1] [62 1] [62 1] [60 2]])

(def beats-per-bar 4)

(def bass-progression
  ;; 12 bars, one root note per bar.
  [36 36 43 43 41 41 36 36 43 43 36 36])

(defn- total-beats
  [degree-durs]
  (reduce + (map second degree-durs)))

(defn- play-melody-note!
  [instrument note dur-sec]
  (case instrument
    :piano  (sampled-piano :note note :amp 0.9 :release 0.4)
    :violin (violin-tone note dur-sec 0.18)
    :both   (do
              (sampled-piano :note note :amp 0.8 :release 0.4)
              (violin-tone note dur-sec 0.14))
    :bell   (bell-tone note dur-sec 0.24)
    :sine   (simple-tone note dur-sec 0.22)
    (bell-tone note dur-sec 0.24)))

(defn- schedule-melody!
  [m bpm instrument]
  (let [beat->sec (/ 60.0 bpm)
        beats     (reductions + 0 (map second twinkle-melody))]
    (doseq [[[note dur] beat] (map vector twinkle-melody beats)]
      (let [sec (* dur beat->sec 0.9)]
        (at (m beat) (play-melody-note! instrument note sec))))))

(defn- schedule-bass!
  [m bars]
  (doseq [[bar root] (map-indexed vector (take bars (cycle bass-progression)))]
    (let [start (* bar beats-per-bar)]
      (at (m start)     (bass-tone root 0.6 0.2))
      (at (m (+ start 2)) (bass-tone root 0.6 0.18)))))

(defn- schedule-click!
  [m bars]
  (doseq [bar (range bars)
          beat (range beats-per-bar)]
    (let [t (+ (* bar beats-per-bar) beat)
          accent? (zero? beat)]
      (at (m t) (metro-click (if accent? 90 84) (if accent? 0.2 0.12))))))

(defn play-twinkle!
  "Play the melody with optional bass and click."
  ([] (play-twinkle! 100 {:bass? true :click? true :melody :piano}))
  ([bpm] (play-twinkle! bpm {:bass? true :click? true :melody :piano}))
  ([bpm {:keys [bass? click? melody]
         :or {bass? true click? true melody :piano}}]
   (let [m      (metronome bpm)
         beats  (total-beats twinkle-melody)
         bars   (int (Math/ceil (/ beats (double beats-per-bar))))]
     (schedule-melody! m bpm melody)
     (when bass? (schedule-bass! m bars))
     (when click? (schedule-click! m bars)))))

(comment
  ;; In REPL:
  ;; (boot-external-server) or (happy-vibes.lesson-0/boot-safe! 48000)
  ;; Default melody uses sampled piano.
  (play-twinkle! 100)
  ;; Without click track:
  (play-twinkle! 100 {:bass? true :click? false})
  ;; Violin-like melody:
  (play-twinkle! 100 {:melody :violin})
  ;; Layer piano + violin:
  (play-twinkle! 100 {:melody :both})
  ;; Melody only (no bass/click):
  (play-twinkle! 100 {:bass? false :click? false :melody :piano})
  (stop))
