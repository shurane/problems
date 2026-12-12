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

(defn soln [line]
  (let [ops (->> line
                 (h/spy "line: ")
                 (str/trim)
                 (#(str/split % #" "))
                 (map #(str/replace % #"^\[|\]$" ""))
                 (map parse-op)
                 (h/spy "result: "))]
    ops))

(soln (slurp "5.in"))
