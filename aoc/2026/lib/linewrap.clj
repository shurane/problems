(ns linewrap
  (:require [clojure.java.shell :as shell]
            [clojure.string :as str]
            [puget.printer :as puget]))

(defn terminal-width []
  (or (try
        (let [{:keys [exit out]} (shell/sh "sh" "-c" "stty size < /dev/tty")]
          (when (zero? exit)
            (let [out (str/trim out)
                  separator (.lastIndexOf out " ")]
              (when (>= separator 0)
                (parse-long (subs out (inc separator)))))))
        (catch Exception _ nil))
      (some-> (System/getenv "COLUMNS") parse-long)
      80))

(def ^:private flat-puget-width 1000000)

(defn- ansi-sequence-end [^String text start]
  (let [length (.length text)]
    (if (and (< (inc start) length)
             (= \u001b (.charAt text start))
             (= \[ (.charAt text (inc start))))
      (let [end (.indexOf text "m" (+ start 2))]
        (if (neg? end) (inc start) (inc end)))
      (inc start))))

(defn- emit-word [^StringBuilder output ^String text width start end word-width column line-empty?]
  (if (neg? start)
    [column line-empty?]
    (let [line-break? (and (not line-empty?) (> (+ column 1 word-width) width))
          separator (cond line-empty? "" line-break? "\n " :else " ")
          next-column (cond line-empty? word-width
                            line-break? (inc word-width)
                            :else (+ column 1 word-width))]
      (.append ^StringBuilder output ^String separator)
      (.append ^StringBuilder output ^CharSequence text (int start) (int end))
      [next-column false])))

(defn- wrap-colored-text [^String text width]
  (let [output (StringBuilder.)
        length (.length text)]
    (loop [i 0
           word-start -1
           word-width 0
           column 0
           line-empty? true]
      (if (>= i length)
        (do
          (emit-word output text width word-start length word-width column line-empty?)
          (.toString output))
        (let [ch (.charAt text i)]
          (cond
            (= ch \u001b)
            (let [end (ansi-sequence-end text i)]
              (recur end (if (neg? word-start) i word-start)
                     word-width column line-empty?))

            (or (= ch \newline) (= ch \return))
            (let [next-i (if (and (= ch \return)
                                  (< (inc i) length)
                                  (= \newline (.charAt text (inc i))))
                           (+ i 2)
                           (inc i))]
              (emit-word output text width word-start i word-width column line-empty?)
              (.append output "\n")
              (recur next-i -1 0 0 true))

            (Character/isWhitespace ch)
            (let [[column line-empty?]
                  (emit-word output text width word-start i word-width column line-empty?)]
              (recur (inc i) -1 0 column line-empty?))

            :else
            (recur (inc i) (if (neg? word-start) i word-start)
                   (inc word-width) column line-empty?)))))))

(defn- normalized-options [opts]
  (let [opts (or opts {})]
    (assoc opts :width (or (:width opts) (terminal-width)))))

(defn- puget-value-string [value opts]
  (let [opts (normalized-options opts)
        wrap? (not= false (:wrap? opts))
        puget-opts (dissoc opts :wrap?)]
    (puget/cprint-str value
                      (assoc puget-opts :width (if wrap? flat-puget-width (:width opts))))))

(defn- render-line [parts opts]
  (let [opts (normalized-options opts)
        text (str/join " " parts)]
    (if (not= false (:wrap? opts))
      (wrap-colored-text text (:width opts))
      text)))

(defn render-values [values opts]
  (let [opts (normalized-options opts)]
    (render-line (map (fn [value]
                        (if (string? value)
                          value
                          (puget-value-string value opts)))
                      values)
                 opts)))

(defn- normalize-label [label]
  (let [label (str label)]
    (cond
      (empty? label) ""
      (Character/isWhitespace (.charAt label (dec (count label)))) label
      :else (str label " "))))

(defn render-labeled-value [label value opts]
  (let [opts (normalized-options opts)
        label (normalize-label label)]
    (render-line (if (empty? label)
                   [(puget-value-string value opts)]
                   [label (puget-value-string value opts)])
                 opts)))
