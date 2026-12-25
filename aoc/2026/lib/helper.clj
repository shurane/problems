(ns helper
  (:require [linewrap :as linewrap]))

(def ^:dynamic *spy-output* true)
(def ^:dynamic *assert-expr-output* true)

(defn labeled-value [label value width]
  (str (linewrap/render-labeled-value label value {:width width :wrap? false}) "\n"))

(defn ^:export cprintln-opts [opts & values]
  (println (linewrap/render-values values opts)))

(defn ^:export cprintln [& values]
  (apply cprintln-opts {} values))

(defn- print-spy-value [opts label value]
  (when *spy-output*
    (println (linewrap/render-labeled-value label value opts))))

(defn ^:export spy-opts [opts label value]
  (print-spy-value opts label value)
  value)

(defn ^:export spy
  ([x]
   (print-spy-value {} "" x)
   x)
  ([label x]
   (print-spy-value {} label x)
   x)
  ([label f x]
   (print-spy-value {} label (f x))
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
             (let [width# (linewrap/terminal-width)]
               (str "Failed expression:\n"
                    (labeled-value "" '~form width#)
                    (labeled-value "got\n" act# width#)
                    (labeled-value "expected\n" exp# width#))))
     (when *assert-expr-output*
       act#)))
