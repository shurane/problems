(require '[clojure.string :as str]
         '[helper :as h :refer [assert-expr]])

(defn valid-period? [line k]
  (boolean
    (reduce
      (fn [lookup [slot ch]]
        ;; this is kind of like union find
        ;; if/elif/else statements
        (cond
          ;; wildcard, just continue
          (= ch \?) lookup
          ;; character matches the slot
          (= (get lookup slot) ch) lookup
          ;; nothing in the slot, fill it with character
          (nil? (get lookup slot)) (assoc lookup slot ch)
          ;; doesn't match, return early. reduced is very neat
          :else (reduced nil)))
      {}
      (map vector (cycle (range k)) line))))

(assert (valid-period? "ab?ab?", 3))
(assert (not (valid-period? "ab?ab?", 2)))


(defn soln [line]
  #_(println "length: " (count line))
  (let [n (count line)
        ;; grab all windows starting from 0
        periods (for [k (range 1 (+ n 1))
                  :when (valid-period? line k)]
                  k)]
    (first periods)))

(assert-expr (= (soln "ab?ab?") 3)) ;; ab?
(assert-expr (= (soln "?ba?b") 3)) ;; ?ba

(assert-expr (= (soln "ro??gb") 6)) ;; ro??gb

(assert-expr (= (soln "rgbrgbrgbr") 3)) ;; rgb
(assert-expr (= (soln "?rv") 2)) ;; vr
(assert-expr (= (soln "o??v???y") 5)) ;; could be ovyvo
(assert-expr (= (soln "?bg?v??") 4)) ;; could be bvbg
(assert-expr (= (soln "??b?????") 1)) ;; b

(reduce +
        (for [line (str/split-lines (slurp "4.in"))]
          (->> line
               str/trim
               soln)))

(soln (str/join(str/split-lines (slurp "4.in"))))
