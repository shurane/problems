(require '[clojure.string :as str]
         '[helper :as h :refer [assert-expr]]
         '[puget.printer :as puget])

(def ex1 "
7-8
6-9,8
1-4,6
5-7,6,2
9-2,4
3-1
8-3
")

(defn parse-line [l]
  (let [[raw-src raw-dests] (str/split l #"-")
        src (parse-long raw-src)
        dests (mapv parse-long (str/split raw-dests #","))]
    [src dests]))

(defn parse [s]
  (map parse-line (str/split-lines (str/trim s))))

(defn one-to-many-to-pairs [one-to-many]
  (for [[src dests] one-to-many
        dest dests]
    [src dest]))

(assert-expr (= (one-to-many-to-pairs [[1 [2 3]]
                                       [4 [5 6 7]]])
                [[1 2]
                 [1 3]
                 [4 5]
                 [4 6]
                 [4 7]]))

(defn make-adjacency-list [edges]
  (reduce
    (fn [graph [src dest]]
        (-> graph
             ;; prepend dest to the front of the adjacency list.
             ;; if nil, it'll be a single element
             ;; otherwise it'll be a :: [b, c, d, ...]
             (update src (fn [existing] (cons dest existing)))
             (update dest (fn [existing] (cons src existing)))))
    {}
    edges))


(defn solve1 [s]
  (-> s
    parse
    one-to-many-to-pairs
    make-adjacency-list
    puget/cprint))

;; (parse-line "7-8")
;; (parse-line "7-8,9")
;; (parse ex1)
(solve1 ex1)
