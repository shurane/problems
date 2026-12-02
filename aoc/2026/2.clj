(require '[clojure.string :as str])

(defn soln [line]
  (def color->idx (zipmap "roygbv" (range)))
;              r o y g b v
  (def table [[6 1 2 3 4 5] ; r
              [5 6 1 2 3 4] ; o
              [4 5 6 1 2 3] ; y
              [3 4 5 6 1 2] ; g
              [2 3 4 5 6 1] ; b
              [1 2 3 4 5 6] ; v
                            ])
  (defn lookup [[current distance] next]
    (let [length (get-in table [current next])]
         [next (+ distance length)]))

  (let [indices (map color->idx line)
        result (reduce lookup [0 0] indices)]
        (second result)))

(defmacro assert-expr [[op actual expected :as form]]
  `(let [act# ~actual
         exp# ~expected]
     (assert (~op act# exp#)
             (str "Failed " '~form ": got " (pr-str act#) ", expected " (pr-str exp#)))
     act#))

(assert-expr (= (soln "obbvb") 16))
(assert-expr (= (soln "roygbv") 11))
(assert-expr (= (soln "vbgyor") 30))
(assert-expr (= (soln "vvvvvv") 35))
(soln (clojure.string/trim (slurp "2.in")))
