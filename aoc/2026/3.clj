(require '[clojure.string :as str]
         '[helper :as h :refer [assert-expr]])

(defn parse-grid [s]
      (->> (str/trim s)
           str/split-lines
           (mapv str/trim)))

(defn soln [lines]
  (let [grid (parse-grid lines)
        n (count grid)
        tree-cells (for [y (range n) x (range n)
                           :when (and (< y n)
                                      (< x n)
                                      (= (get-in grid [y x]) \#))]
                            (h/spy "tree: " [y x]))
        squares (for [[y x] tree-cells
                                d (range 1 n)
                               :let [y2 (+ y d)
                                     x2 (+ x d)]
                               :when (and (< y2 n)
                                          (< x2 n)
                                          (= (get-in grid [y2 x ]) \#)
                                          (= (get-in grid [y  x2]) \#)
                                          (= (get-in grid [y2 x2]) \#))]
                            (h/spy "square: " [[y x] [y2 x2]]))
        ]
    (count squares)))

(assert-expr (= (soln "
#...#
.....
.....
.....
#...#
") 1))

(assert-expr (= (soln "
.#..#
.....
.....
.#..#
.....
") 1))

(assert-expr (= (soln "
.....
.....
.##..
.##..
.....
") 1))

(assert-expr (= (soln "
.....
.....
.##..
.##..
.....
") 1))


(assert-expr (= (soln "
#..#
.##.
.##.
#..#
") 2))

(assert-expr (= (soln "
#...#
.....
..#.#
.....
#.#.#
") 2))

(assert-expr (= (soln "
#...#..
.......
..#...#
.......
#...#..
.......
..#...#
") 2))

(assert-expr (= (soln "
#####
#####
#####
#####
#####
") 30))

(soln (slurp "3.in"))
