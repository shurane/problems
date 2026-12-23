(require '[clojure.string :as str]
         '[helper :as h :refer [assert-expr]])

(defn parse-op [^String op]
  (condp re-matches op
    #"(\d)" :>> (fn [[_ x]] (vector :insert (parse-long x)))
    #"\*(\d)" :>> (fn [[_ x]] (vector :multiply (parse-long x)))
    #"\/(\d)" :>> (fn [[_ x]] (vector :divide (parse-long x)))
    #"(\d)->(\d)" :>> (fn [[_ a b]] (vector :replace (parse-long a) (parse-long b)))
    #"oct" [:oct]
    #"bksp" [:bksp]))

(defn get-digits
 ([x] (get-digits x 10))
 ([x base]
  (if (zero? x)
   [0]
   (loop [x x digits []]
     (if (zero? x)
       digits
       (recur (quot x base)
              (conj digits (mod x base))))))))

(defn get-digits-in-place
  ([x] (get-digits-in-place x 10))
  ([x base]
   (if (zero? x)
     (list 0)
     (map #(mod % base)
       (take-while pos? (iterate #(quot % base) x))))))

;; takes a number, gets all the digits in reverse in `base`, and applies a function to each digit
;; then returns the result. skips intermediate vector allocation and recursion with loop/recur
(defn transform-digits [x base transform]
  (loop [remaining x
         result 0
         place 1]
    (let [digit (mod remaining base)
          remaining (quot remaining base)
          result (+ result (* (transform digit) place))]
      (if (zero? remaining)
        result
        (recur remaining
               result
               (* place 10))))))

(defn octal-digits ^long [^long x]
  (transform-digits x 8 identity))

(defn replace-digits ^long [^long x ^long a ^long b]
  (transform-digits x 10 #(if (= % a) b %)))

(h/without-output
  (assert-expr (= (get-digits 123) (rseq [1 2 3])))
  (assert-expr (= (get-digits 123 8) (rseq [1 7 3])))
  (assert-expr (= (get-digits-in-place 123) (rseq [1 2 3])))
  (assert-expr (= (get-digits-in-place 123 8) (rseq [1 7 3])))
  (assert-expr (= (transform-digits 123 10 identity) 123))
  (assert-expr (= (transform-digits 123 8 identity) 173))
  (assert-expr (= (octal-digits 123) 173))
  (assert-expr (= (octal-digits 173) 255))
  (assert-expr (= (replace-digits 0 0 4) 4))
  (assert-expr (= (replace-digits 123 2 9) 193))
  (assert-expr (= (replace-digits 123 1 9) 923)))

;; TODO: consider constructors for operations, i.e.
;; (defn insert-op [digit] [:insert digit])
;; (defn multiply-op [factor] [:multiply factor])
(defn apply-op ^long [^long value [op & args]]
  (case op
    :insert   (+ (* value 10) (first args))
    :multiply (* value (first args))
    :divide   (quot value (first args))
    :replace  (replace-digits value (first args) (second args))
    :oct      (octal-digits value)
    :bksp     (quot value 10)))

(h/without-output
  (assert-expr (= (apply-op 123 [:insert 1]) 1231))
  (assert-expr (= (apply-op 123 [:multiply 2]) 246))
  (assert-expr (= (apply-op 123 [:divide 10]) 12))
  (assert-expr (= (apply-op 123 [:replace 1 9]) 923))
  (assert-expr (= (apply-op 123 [:oct]) 173))
  (assert-expr (= (apply-op 123 [:bksp]) 12)))

(defn reachable-from [^long value ops]
  (map #(apply-op value %) ops))

(h/with-output
  (assert-expr (= (reachable-from 1 [[:insert 1] [:multiply 2]]) [11 2]))
  (assert-expr (= (reachable-from 1 [[:divide 10] [:replace 1 9]]) [0 9])))

(defn apply-ops ^long [^long value ops]
  (reduce apply-op value ops))

(h/without-output
  (assert-expr (= (apply-ops 123 [[:insert 1] [:insert 1]]) 12311))
  (assert-expr (= (apply-ops 111 [[:multiply 2] [:multiply 2]]) 444))
  (assert-expr (= (apply-ops 111 [[:replace 1 9] [:replace 9 2]]) 222)))

;; this is very similar to generating combinations in an iterative language
;; helper to help store each generated combination
;; main function to set up the initial values for the helper
(defn extend-combinations [values k prefix]
  (cons prefix
    (when (pos? k)
      (mapcat #(extend-combinations
                 values
                 (dec k)
                 (conj prefix %))
              values))))

(defn generate-combinations [values k]
  (extend-combinations values k []))

(h/without-output
  (assert-expr
    (= (frequencies (generate-combinations [1 2] 2))
       (frequencies
         [[]
          [1]
          [2]
          [1 1]
          [1 2]
          [2 1]
          [2 2]]))))

(defn calculate ^long [^long value ops k]
  (let [op-seqs (generate-combinations ops k)
        values (map #(apply-ops value %) op-seqs)
        uniques (distinct values)
        uniques-sum (reduce + uniques)]
    uniques-sum))

(h/without-output
  (assert-expr
    (= (calculate 0 [[:insert 1] [:multiply 2]] 2)
       (reduce + [0 1 11 2]))))

(defn reachable-values ^java.util.BitSet [init-values top ops]
  (let [queue (into clojure.lang.PersistentQueue/EMPTY init-values)
        seen (java.util.BitSet. (inc top))]
       (doseq [value init-values]
         (.set seen value))
       (loop [queue queue
              seen seen]
         (if-not (empty? queue)
           (let [current (peek queue)
                 remaining (pop queue)
                 remaining+more (reduce
                                 (fn [new-values value]
                                   (if (or (not (<= 0 value top))
                                           (.get seen value))
                                     new-values
                                     (do
                                       (.set seen value)
                                       (conj new-values value))))
                                 remaining
                                 (reachable-from current ops))]
             (recur remaining+more seen))
           seen))))

(h/without-output
  (assert-expr
    (= (reachable-values [0] 10 [[:insert 1] [:multiply 2]])
       (doto (java.util.BitSet. 11)
         (.set 0)
         (.set 1)
         (.set 2)
         (.set 4)
         (.set 8)))))

(defn bitset-values [^java.util.BitSet bitset]
  (for [i (range (.length bitset))
        :when (.get bitset i)]
       i))

(defn soln [line]
  (let [ops (->> line
                 ;; (h/spy "line: ")
                 (str/trim)
                 (#(str/split % #" "))
                 (map #(str/replace % #"^\[|\]$" ""))
                 (map parse-op)
                 (h/spy "result:\n"))
        reachable-3-steps-sum (calculate 0 ops 3)
        reachable-all-sum (reduce + (bitset-values (reachable-values [0] 9999 ops)))]
    [reachable-3-steps-sum reachable-all-sum]))

(soln "[9] [*9] [/2] [1->9] [oct] [bksp]")
(soln (slurp "5.in"))
