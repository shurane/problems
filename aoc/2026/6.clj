(require '[clojure.string :as str]
         '[clojure.set :as set]
         '[helper :as h :refer [assert-expr]])

(def example-1
  (str/join "\n"
            ["7-8"
             "6-9,8"
             "1-4,6"
             "5-7,6,2"
             "9-2,4"
             "3-1"
             "8-3"]))

;; 4--9--2
;; |  |  |
;; 1--6--5
;; |  |  |
;; 3--8--7
;;
;; 6 is the center, 4, 2, 3, 7 are the corners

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

(defn make-adjacency-list [edges]
  (reduce
    (fn [graph [src dest]]
        (as-> graph $
             ;; prepend dest to the front of the adjacency list.
             ;; if nil, it'll be a single element
             ;; otherwise it'll be a :: [b, c, d, ...]
             (update $ src (fnil conj #{}) dest)
             (update $ dest (fnil conj #{}) src)))
    {}
    edges))


(h/without-output
  (assert-expr (= (parse-line "7-8")
                  [7 [8]]))
  (assert-expr (= (parse-line "7-8,9")
                  [7 [8 9]]))
  (assert-expr (= (parse example-1)
                  (list
                    [7 [8]]
                    [6 [9 8]]
                    [1 [4 6]]
                    [5 [7 6 2]]
                    [9 [2 4]]
                    [3 [1]]
                    [8 [3]])))
  (assert-expr (= (one-to-many-to-pairs [[1 [2 3]]
                                         [4 [5 6 7]]])
                  [[1 2]
                   [1 3]
                   [4 5]
                   [4 6]
                   [4 7]]))
  (assert-expr (= (make-adjacency-list [[1 2] [1 3] [4 5] [4 6] [4 7]])
                  {1 #{2 3}
                   2 #{1}
                   3 #{1}
                   4 #{5 6 7}
                   5 #{4}
                   6 #{4}
                   7 #{4}})))

(defn next-diagonal-step [graph corner seen]
  #_(h/cprintln "next-diagonal-step" corner)
  (let [neighbors (get graph corner)
        [a b] (filter (comp not seen) neighbors) ;; find edges a and b that this corner is connected to
        next-seen (conj seen a b corner)
        next-neighbors (set/intersection
                         (get graph a)
                         (get graph b))
        next-neighbors-without-seen (set/difference next-neighbors next-seen)
        next-corner (first next-neighbors-without-seen)]
    #_(h/cprintln "traversing:" a b "next seen:" next-seen "next corner:" next-corner)
    [next-corner next-seen]))

(defn traverse-diagonal [graph corner]
  (loop [corner corner
         seen #{}
         diagonal []]
    #_(h/cprintln "corner:" corner "edges:" (get graph corner) "diagonal:" diagonal)
    (if (= (count (get graph corner)) 0)
     diagonal
     (let [diagonal (cons corner diagonal)
           [next-corner next-seen] (next-diagonal-step graph corner seen)]
       (recur next-corner next-seen diagonal)))))

(defn find-center [graph]
  (let [corner-entry (first (filter #(= (count (val %)) 2) graph))
        corner (key corner-entry)
        diagonal (traverse-diagonal graph corner)
        center (nth diagonal (quot (count diagonal) 2))]
      (h/cprintln "corner:" corner "diagonal: " diagonal "center: " center)
      center))

(defn soln [s]
  (->> s
    parse
    one-to-many-to-pairs
    make-adjacency-list
    #_(h/spy "graph:\n")
    find-center))

(soln example-1)
(soln (slurp "6.in"))
