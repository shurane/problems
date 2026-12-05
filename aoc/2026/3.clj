(require '[clojure.string :as str]
         '[helper :as h :refer [assert-expr]])

(defn parse-grid [s]
  (->> (str/trim s)
       str/split-lines
       (mapv str/trim)))

(defn soln [input]
  (let [grid (parse-grid input)
        n (count grid)
        tree-cells (set (for [y (range n) x (range n)
                              :when (= (get-in grid [y x]) \#)]
                          (->> [y x]
                               #_(h/spy "tree: "))))
        squares (for [[y x] tree-cells
                      d (range 1 (- n (max y x)))
                      :let [y2 (+ y d)
                            x2 (+ x d)]
                      :when (every? tree-cells [[y2 x] [y x2] [y2 x2]])]
                  (->> [[y x] [y2 x2]]
                       #_(h/spy "square: ")))]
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
