(require '[clojure.string :as str]
         '[helper :as h :refer [assert-expr]])

(defn parse-grid [s]
  (->> (str/trim s)
       str/split-lines
       (mapv str/trim)))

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
        tree? (fn [y x]
                (and (< -1 y n)
                     (< -1 x n)
                     (aget has-tree (+ (* y n) x))))
        ;; optimization would be to project from existing 2 points to the other 2
        ;; so you don't enumerate the whole matrix
        part1-squares (for [[y1 x1] trees
                            d (range 1 (- n (max y1 x1)))
                            :let [y2 (+ y1 d)
                                  x2 (+ x1 d)]
                            :when (and (tree? y2 x1)
                                       (tree? y1 x2)
                                       (tree? y2 x2))]
                        (->> [[y1 x1] [y2 x2]]
                             #_(h/spy "square: ")))
        m (count trees)
        part2-squares (for [i (range m)
                            :let [[y1 x1 :as p1] (trees i)]
                            j (range (inc i) m)
                            :let [[y2 x2 :as p2] (trees j)]
                            ;; initial direction vector from the delta of p2 and p1
                            ;; rotate d1 around perimeter: p3 = p2 + d2 and p4 = p3 + d3
                            :let [d1y (- y2 y1)
                                  d1x (- x2 x1)]
                            ;; don't visit same square multiple times
                            ;; we only care about when dy > 0 and dx <= 0
                            ;; means direction is down and maybe to the left (↓ or ↙)
                            :when (and (> d1y 0) (<= d1x 0))
                            ;; rotate clockwise 90° [dy dx] -> [-dx dy]
                            :let [d2y (- d1x)
                                  d2x (+ d1y)
                                  y3 (+ y2 d2y)
                                  x3 (+ x2 d2x)]
                            :when (tree? y3 x3)
                            :let [d3y (- d2x)
                                  d3x (+ d2y)
                                  y4 (+ y3 d3y)
                                  x4 (+ x3 d3x)]
                            :when (tree? y4 x4)]
                        (->> [p1 p2 [y3 x3] [y4 x4]]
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
