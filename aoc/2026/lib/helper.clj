(ns helper
  (:require [clojure.java.shell :as shell]
            [puget.printer :as puget]))

(def ^:dynamic *spy-output* true)
(def ^:dynamic *assert-expr-output* true)

(defn ^:export spy
  ([label x]   (when *spy-output* (println label x)) x)
  ([label f x] (when *spy-output* (println label (f x))) x))

;; used to silence spy
(defmacro ^:export without-spy [& body]
  `(binding [*spy-output* false] ~@body))

(defmacro ^:export with-spy [& body]
  `(binding [*spy-output* true] ~@body))

(defmacro ^:export without-output [& body]
  `(binding [*assert-expr-output* false] ~@body))

(defmacro ^:export with-output [& body]
  `(binding [*assert-expr-output* true] ~@body))

(defn terminal-width []
  (or (try
        (let [{:keys [exit out]} (shell/sh "sh" "-c" "stty size < /dev/tty")]
          (when (zero? exit)
            (some-> (second (re-seq #"\d+" out)) parse-long)))
        (catch Exception _ nil))
      (some-> (System/getenv "COLUMNS") parse-long)
      80))

(defmacro ^:export assert-expr [[op actual expected :as form]]
  `(let [act# ~actual
         exp# ~expected]
     (assert (~op act# exp#)
             (let [width# (terminal-width)]
               (str "Failed expression:\n" (with-out-str (puget/cprint '~form {:width width#}))
                    "got\n" (with-out-str (puget/cprint act# {:width width#}))
                    "expected\n" (with-out-str (puget/cprint exp# {:width width#})))))
     (when *assert-expr-output*
       act#)))
