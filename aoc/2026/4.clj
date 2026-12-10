(require '[helper :as h :refer [assert-expr]])

(defn str-compare? [s t]
  (and
   (= (count s) (count t))
   (every? true? (map #(or
                        (= %1 %2)
                        (= %1 \?)
                        (= %2 \?)) s t))))

(assert (str-compare? "ab?" "ab?"))
(assert (str-compare? "?b?" "ab?"))
(assert (not (str-compare? "abc" "ab")))

(defn soln [line]
  (println "line: " line)
  (let [n (count line)
        ;; grab all windows starting from 0
        windows (for [k (range 1 (+ n 1))]
                  (h/spy "k: " (subs line 0 k)))
        shortest (for [w windows
                       :when (->> w
                                  cycle
                                  (take n)
                                  (h/spy "take n:")
                                  (str-compare? line)
                                  (h/spy "str-compare?:"))]
                   (count w))]
    shortest))

;; (assert-expr (= (first (soln "ab?ab?")) 3)) ;; ab?
(assert-expr (= (first (soln "?ba?b")) 3)) ;; ?ba
;;
;; (assert-expr (= (first (soln "ro??gb")) 6)) ;; ro??gb
;;
;; (assert-expr (= (first (soln "rgbrgbrgbr")) 3)) ;; rgb
;; (assert-expr (= (first (soln "?rv")) 2)) ;; vr
;; (assert-expr (= (first (soln "o??v???y")) 5)) ;; could be ovyvo
;; (assert-expr (= (first (soln "?bg?v??")) 4)) ;; could be bvbg
;; (assert-expr (= (first (soln "??b?????")) 1)) ;; b
