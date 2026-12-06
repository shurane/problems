(ns helper)

(def ^:dynamic *spy* true)

(defn ^:export spy
  ([label x]   (when *spy* (println label x)) x)
  ([label f x] (when *spy* (println label (f x))) x))

;; used to silence spy
(defmacro ^:export without-spy [& body]
  `(binding [*spy* false] ~@body))

(defmacro ^:export assert-expr [[op actual expected :as form]]
  `(let [act# ~actual
         exp# ~expected]
     (assert (~op act# exp#)
             (str "Failed " '~form ": got " (pr-str act#) ", expected " (pr-str exp#)))
     act#))
