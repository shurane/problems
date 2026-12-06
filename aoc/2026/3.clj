(require '[clojure.string :as str]
         '[helper :as h :refer [assert-expr]])

(defn parse-grid [s]
  (->> (str/trim s)
       str/split-lines
       (mapv str/trim)))

(defn rot-cw [[y x]]
  [(- x) y])

(defn rot-ccw [[y x]]
  [x (- y)])

(defn soln [input]
  (let [grid (parse-grid input)
        n (count grid)
        ;; use sorted-set to sort by y increasing, then x increasing
        tree-cells (into (sorted-set)
                         (for [y (range n) x (range n)
                               :when (= (get-in grid [y x]) \#)]
                           (->> [y x]
                                #_(h/spy "tree: "))))
        ;; optimization would be to project from existing 2 points to the other 2
        ;; so you don't enumerate the whole matrix
        squares (for [[y x] tree-cells
                      d (range 1 (- n (max y x)))
                      :let [y2 (+ y d)
                            x2 (+ x d)]
                      :when (every? tree-cells [[y2 x] [y x2] [y2 x2]])]
                  (->> [[y x] [y2 x2]]
                       #_(h/spy "square: ")))

        squares-rotated (set (for [[p1 & remaining] (take-while seq (iterate rest tree-cells))
                                   p2 remaining
                                   ;; initial direction vector from the delta of p2 and p1
                                   :let [[dy dx :as d1] (mapv - p2 p1)
                                         d2 (rot-cw d1)
                                         d3 (rot-cw d2)
                                         p3 (mapv + p2 d2)
                                         p4 (mapv + p3 d3)]
                                   ;; don't visit same square multiple times
                                   ;; we only care about when dy > 0 and dx <= 0
                                   ;; means direction is down and maybe to the left (↓ or ↙)
                                   :when (and
                                          (> dy 0)
                                          (<= dx 0)
                                          (every? tree-cells [p3 p4]))]
                               (->> [p1 p2 p3 p4]
                                    (h/spy "corners:"))))]
    [(count squares) (count squares-rotated)]))

(assert-expr (= (first (soln "
#...#
.....
.....
.....
#...#
")) 1))

(assert-expr (= (first (soln "
.#..#
.....
.....
.#..#
.....
")) 1))

(assert-expr (= (first (soln "
.....
.....
.##..
.##..
.....
")) 1))

(assert-expr (= (first (soln "
.....
.....
.##..
.##..
.....
")) 1))

(assert-expr (= (first (soln "
#..#
.##.
.##.
#..#
")) 2))

(assert-expr (= (first (soln "
#...#
.....
..#.#
.....
#.#.#
")) 2))

(assert-expr (= (first (soln "
#...#..
.......
..#...#
.......
#...#..
.......
..#...#
")) 2))

(h/without-spy (assert-expr (= (first (soln "
#####
#####
#####
#####
#####
")) 30)))

(assert-expr (= (second (soln "
#...#
.....
.....
.....
#...#
")) 1))

(assert-expr (= (second (soln "
.#...
....#
.....
#....
...#.
")) 1))

(assert-expr (= (second (soln "
..#..
.....
#...#
.....
..#..
")) 1))

(assert-expr (= (second (soln "
....#..
.......
#......
.......
......#
.......
..#....
")) 1))

(assert-expr (= (second (soln "
#..#..#
.......
.......
#..#..#
.......
.......
#..#..#
")) 6))

(assert-expr (= (second (soln "
..#....
....#..
.#....#
...#...
#....#.
..#....
....#..
")) 6))

(assert-expr (= (second (soln "
#.###
.##.#
##.##
.#.#.
.##.#
")) 5))

(h/without-spy (assert-expr (= (second (soln "
#######
#######
#######
#######
#######
#######
#######
")) 196)))

(h/without-spy (soln (slurp "3.in")))
