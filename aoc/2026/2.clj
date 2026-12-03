(require '[clojure.string :as str])

(def ^:const colors "roygbv")

(defn spy
  ([label x]   (println label x) x)
  ([label f x] (println label (f x)) x))

(def frequencies' (fn [items]
                    (reduce (fn [counts item]
                              (update counts item (fnil inc 0)))
                            {}
                            items)))

(defn soln [line]
  (let [color->idx (zipmap colors (range))
        idx->color (zipmap (range) colors)
        ; r o y g b v
        table [[6 1 2 3 4 5]  ; r
               [5 6 1 2 3 4]  ; o
               [4 5 6 1 2 3]  ; y
               [3 4 5 6 1 2]  ; g
               [2 3 4 5 6 1]  ; b
               [1 2 3 4 5 6]] ; v
        travel-helper (fn [[current distance] next]
                 (let [length (get-in table [current next])]
                   [next (+ distance length)]))
        travel (fn [lst] (reduce travel-helper [0 0] lst)) ; initial: 'r', distance: 0
        indices (map color->idx line)
        max-distance (fn [lst]
                       (let [; use the first row in the table as a reference
                             ; rvbgyo should be the sort order
                             cmp (fn [a b]
                                   (> (get-in table [0 a])
                                      (get-in table [0 b])))
                             uniques (frequencies' lst)
                             ; r->r, o->o, ... v ->v, these are all the same length
                             same-to-same-distances (->> uniques
                                                         (map second) ; grab second value
                                                         (map dec) ; decrement by 1, since we only want same-to-same
                                                         (reduce +) ; add up all the values
                                                         (* (count colors))) ; multiply by colors length for the steps
                             diff-to-diff-distances (->> uniques
                                                         (map first)
                                                         (sort cmp)
                                                         ; (spy "as values: ")
                                                         ; (spy "as colors: " #(str/join (map idx->color %)))
                                                         (travel)
                                                         ; (spy "after travel: ")
                                                         (second))]
                         ; (println "string" line
                         ;          "sorted" (str/join (map idx->color (sort cmp (map color->idx line))))
                         ;          "same" same-to-same-distances
                         ;          "diff" diff-to-diff-distances)
                         (+ same-to-same-distances diff-to-diff-distances)))
        part1 (second (travel indices))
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
