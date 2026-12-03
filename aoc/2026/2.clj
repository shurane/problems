(require '[clojure.string :as str])

(def ^:const colors "roygbv")

(defn spy
  ([label x]   (println label x) x)
  ([label f x] (println label (f x)) x))

(defn frequencies' [items]
  (reduce (fn [counts item]
            (update counts item (fnil inc 0)))
          {}
          items))

(def color->idx (zipmap colors (range)))

(def idx->color (zipmap (range) colors))

;;           r o y g b v
(def table [[6 1 2 3 4 5]   ; r
            [5 6 1 2 3 4]   ; o
            [4 5 6 1 2 3]   ; y
            [3 4 5 6 1 2]   ; g
            [2 3 4 5 6 1]   ; b
            [1 2 3 4 5 6]]) ; v

(defn travel-distance [indices]
  (->> indices
       (reduce (fn [[current distance] to]
                 (let [length (get-in table [current to])]
                   [to (+ distance length)]))
               ;; initial: \r, distance: 0
               [0 0])
       second))

(defn max-distance [indices]
  (let [counts (frequencies' indices)
        ;; r->r, o->o, ... v ->v, these are all the same length
        same-to-same-distances (->> counts
                                    vals
                                    (map dec) ; decrement by 1, since we only want same-to-same
                                    (reduce +) ; add up all the values
                                    (* (count colors))) ; multiply by colors length for the steps
        diff-to-diff-distances (->> counts
                                    keys
                                    ;; use the first row in the table as a reference
                                    ;; rvbgyo should be the sort order
                                    (sort-by #(get-in table [0 %]) >)
                                    #_(spy "as values: ")
                                    #_(spy "as colors: " #(str/join (map idx->color %)))
                                    travel-distance)]

     #_(println "string" (str/join (map idx->color indices))
                "sorted" (->> indices
                              (sort-by #(get-in table [0 %]) >)
                              (map idx->color)
                              str/join)
                "same" same-to-same-distances
                "diff" diff-to-diff-distances)
    (+ same-to-same-distances diff-to-diff-distances)))

(defn soln [line]
  (let [indices (map color->idx line)
        part1 (travel-distance indices)
        part2 (max-distance indices)]
    [part1 part2]))

(defmacro assert-expr [[op actual expected :as form]]
  `(let [act# ~actual
         exp# ~expected]
     (assert (~op act# exp#)
             (str "Failed " '~form ": got " (pr-str act#) ", expected " (pr-str exp#)))
     act#))

(assert-expr (= (first (soln "obbvb")) 16))
(assert-expr (= (first (soln "roygbv")) 11))
(assert-expr (= (first (soln "vbgyor")) 30))
(assert-expr (= (first (soln "vvvvvv")) 35))

(assert-expr (= (second (soln "rybryb")) 32))
(assert-expr (= (second (soln "vrvbvg")) 33))

(soln (str/trim (slurp "2.in")))
