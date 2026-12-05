(ns helper)

(defn ^:export spy
  ([label x]   (println label x) x)
  ([label f x] (println label (f x)) x))

(defmacro ^:export assert-expr [[op actual expected :as form]]
  `(let [act# ~actual
         exp# ~expected]
     (assert (~op act# exp#)
             (str "Failed " '~form ": got " (pr-str act#) ", expected " (pr-str exp#)))
     act#))
