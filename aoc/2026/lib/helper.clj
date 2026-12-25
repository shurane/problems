(ns helper
  (:require [clojure.java.shell :as shell]
            [puget.printer :as puget]))

(def ^:dynamic *spy-output* true)
(def ^:dynamic *assert-expr-output* true)

(defn terminal-width []
  (or (try
        (let [{:keys [exit out]} (shell/sh "sh" "-c" "stty size < /dev/tty")]
          (when (zero? exit)
            (some-> (second (re-seq #"\d+" out)) parse-long)))
        (catch Exception _ nil))
      (some-> (System/getenv "COLUMNS") parse-long)
      80))

(defn labeled-value [label value width]
  (let [label (str label)
        label (cond
                (empty? label) ""
                (Character/isWhitespace (.charAt label (dec (count label)))) label
                :else (str label " "))]
    (str label (puget/cprint-str value {:width width}) "\n")))

(defn ^:export cprintln-opts [opts & values]
  (apply println (map (fn [value]
                        (if (string? value)
                          value
                          (puget/cprint-str value opts)))
                      values)))

(defn ^:export cprintln [& values]
  (apply cprintln-opts {:width (terminal-width)} values))

(defn- print-spy-value [label value]
  (when *spy-output*
    (print (labeled-value label value (terminal-width)))))

(defn ^:export spy
  ([x]
   (print-spy-value "" x)
   x)
  ([label x]
   (print-spy-value label x)
   x)
  ([label f x]
   (when *spy-output*
     (print (labeled-value label (f x) (terminal-width))))
   x))

;; used to silence spy
(defmacro ^:export without-spy [& body]
  `(binding [*spy-output* false] ~@body))

(defmacro ^:export with-spy [& body]
  `(binding [*spy-output* true] ~@body))

(defmacro ^:export without-output [& body]
  `(binding [*assert-expr-output* false] ~@body))

(defmacro ^:export with-output [& body]
  `(binding [*assert-expr-output* true] ~@body))

(defmacro ^:export assert-expr [[op actual expected :as form]]
  `(let [act# ~actual
         exp# ~expected]
     (assert (~op act# exp#)
             (let [width# (terminal-width)]
               (str "Failed expression:\n"
                    (labeled-value "" '~form width#)
                    (labeled-value "got\n" act# width#)
                    (labeled-value "expected\n" exp# width#))))
     (when *assert-expr-output*
       act#)))
