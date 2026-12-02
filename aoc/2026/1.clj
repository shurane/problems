(require '[clojure.string :as str])

(defn soln [filename]
  (let [lines (str/split-lines (slurp filename))
        nums (map parse-long lines)
        counts (reduce (fn [counts item]
          (update counts item (fnil inc 0)))
          {}
          nums)
        ordered (sort-by val > counts)
        top (take 3 ordered)
        bottom (take 3 (reverse ordered))
        result-top (apply * (map key top))
        result-bottom (apply * (map key bottom))]

    [result-top, result-bottom]))

(soln "1.sample.in")
(soln "1.in")
