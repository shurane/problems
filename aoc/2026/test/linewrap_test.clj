(ns linewrap-test
  (:require [clojure.string :as str]
            [clojure.test :refer [deftest is]]
            [linewrap :as linewrap]
            [puget.printer :as puget]))

(def ansi-pattern #"\u001b\[[0-?]*[ -/]*[@-~]")

(defn plain [text]
  (str/replace text ansi-pattern ""))

(deftest wraps-a-flat-collection-at-whitespace
  (let [printed (linewrap/render-values [(list 111 222 333)] {:width 10})]
    (is (= "(111 222\n 333)" (plain printed)))
    (is (re-find ansi-pattern printed))))

(deftest leaves-a-single-value-on-one-line
  (is (= ":ready"
         (plain (linewrap/render-values [:ready] {:width 10})))))

(deftest wraps-nested-collections
  (let [value {:nested [1 #{2 3}]
               :more {:x [4 5]}}
        printed (plain (linewrap/render-values [value] {:width 18}))]
    (is (str/includes? printed "\n"))
    (is (= value (read-string printed)))))

(deftest wraps-at-spaces-inside-printed-strings
  (is (= "\"a\n phrase\n with\n spaces\""
         (plain (linewrap/render-labeled-value "" "a phrase with spaces" {:width 8})))))

(deftest wrap-false-uses-pugets-layout
  (let [value (list 1 2 3 4)
        expected (plain (puget/cprint-str value {:width 8}))
        actual (plain (linewrap/render-values [value] {:width 8 :wrap? false}))]
    (is (= expected actual))))


;; Optional REPL benchmark: (linewrap-test/benchmark-linewrap)
;; Example Pi baseline, width 40, 4 warmups / 10 samples:
;; 10k chars: single token ~11 ms, many spaces ~7 ms
;; 100k chars: single token ~23 ms, many spaces ~21 ms
(defn benchmark-linewrap
  ([] (benchmark-linewrap [10000 100000] 10 4))
  ([sizes repetitions warmups]
   (vec
     (for [size sizes
           [shape text] [[:single-token (apply str (repeat size "x"))]
                         [:many-spaces (apply str (repeat (quot size 9) "abc defg "))]]]
       (do
         (dotimes [_ warmups]
           (linewrap/render-values [text] {:width 40}))
         (let [start (System/nanoTime)
               _ (dotimes [_ repetitions]
                   (linewrap/render-values [text] {:width 40}))
               result {:chars (count text)
                       :shape shape
                       :avg-ms (/ (double (- (System/nanoTime) start))
                                  (* repetitions 1000000.0))}]
           (println result)
           result))))))

(deftest linewrap-performance
  (is (= 4 (count (benchmark-linewrap)))))
