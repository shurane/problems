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

;; octal-digits and replace-digits are so jank... there's definitely a better way to write these
(defn octal-digits [^long x]
  (let [digits (loop [x x acc []]
                 (if (zero? x)
                   acc
                   (recur
                    (quot x 8)
                    (conj acc (mod x 8)))))
        result (->> digits
                    reverse
                    (reduce (fn [acc x] (+ (* 10 acc) x))))]
      result))

(defn replace-digits [^long x ^long a ^long b]
  (let [digits (loop [x x acc []]
                 (if (zero? x)
                   acc
                   (recur
                    (quot x 10)
                    (conj acc (if (= (mod x 10) a)
                                b
                                (mod x 10))))))
        result (->> digits
                    reverse
                    (reduce (fn [acc x] (+ (* 10 acc) x))))]
      result))

(assert-expr (= (octal-digits 123) 173))
(assert-expr (= (octal-digits 173) 255))
(assert-expr (= (replace-digits 123 2 9) 193))
(assert-expr (= (replace-digits 123 1 9) 923))

(defn apply-op ^long [^long value [op & args]]
  (case op
    :insert   (+ (* value 10) (first args))
    :multiply (* value (first args))
    :divide   (quot value (first args))
    :replace  (replace-digits value (first args) (second args))
    :oct      (octal-digits value)
    :bksp     (quot value 10)))

(assert-expr (= (apply-op 123 [:insert 1]) 1231))
(assert-expr (= (apply-op 123 [:multiply 2]) 246))
(assert-expr (= (apply-op 123 [:divide 10]) 12))
(assert-expr (= (apply-op 123 [:replace 1 9]) 923))
(assert-expr (= (apply-op 123 [:oct]) 173))
(assert-expr (= (apply-op 123 [:bksp]) 12))

(defn calculate ^long [^long value ops] 0)

(defn soln [line]
  (let [ops (->> line
                 (h/spy "line: ")
                 (str/trim)
                 (#(str/split % #" "))
                 (map #(str/replace % #"^\[|\]$" ""))
                 (map parse-op)
                 (h/spy "result: "))
        possible-values (calculate 0 ops)]
    ops))

(soln (slurp "5.in"))
