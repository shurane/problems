(require '[clojure.string :as str]
         '[helper :as h :refer [assert-expr]])

(defn parse-grid [s]
  (->> (str/trim s)
       str/split-lines
       (mapv str/trim)))

(defn rot-cw [[y x]]
  [(- x) y])

;; apparently much faster than (mapv + coll1 coll2 ... collN)
(defn pt+ [[y1 x1] [y2 x2]] [(+ y1 y2) (+ x1 x2)])
(defn pt- [[y1 x1] [y2 x2]] [(- y1 y2) (- x1 x2)])

(defn soln [input]
  (let [grid (parse-grid input)
        n (count grid)
        ^booleans has-tree (boolean-array (* n n))
        ;; row-by-row scan sorts by y increasing, then x increasing
        trees (vec (for [y (range n) x (range n)
                         :when (= (get-in grid [y x]) \#)]
                     (->> [y x]
                          (#(do (aset has-tree (+ (* y n) x) true) %))
                          #_(h/spy "tree: "))))
        tree? (fn [[y x]]
                (and (< -1 y n)
                     (< -1 x n)
                     (aget has-tree (+ (* y n) x))))
        ;; optimization would be to project from existing 2 points to the other 2
        ;; so you don't enumerate the whole matrix
        part1-squares (for [[y x] trees
                            d (range 1 (- n (max y x)))
                            :let [y2 (+ y d)
                                  x2 (+ x d)]
                            :when (every? tree? [[y2 x] [y x2] [y2 x2]])]
                        (->> [[y x] [y2 x2]]
                             #_(h/spy "square: ")))

        part2-squares (for [[p1 & remaining] (take-while seq (iterate rest trees))
                            p2 remaining
                            ;; initial direction vector from the delta of p2 and p1
                            ;; rotate d1 around perimeter: p3 = p2 + d2 and p4 = p3 + d3
                            :let [[dy dx :as d1] (pt- p2 p1)]
                            ;; don't visit same square multiple times
                            ;; we only care about when dy > 0 and dx <= 0
                            ;; means direction is down and maybe to the left (↓ or ↙)
                            :when (and (> dy 0) (<= dx 0))
                            :let [d2 (rot-cw d1)
                                  p3 (pt+ p2 d2)]
                            :when (tree? p3)
                            :let [d3 (rot-cw d2)
                                  p4 (pt+ p3 d3)]
                            :when (tree? p4)]
                        (->> [p1 p2 p3 p4]
                             (h/spy "corners:")))]
    [(count part1-squares) (count part2-squares)]))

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
