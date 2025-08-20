(ns main
  (:require [constraints :refer [constraints preferences]]
            [dayMap :refer [dayMap]]))

(defn conflict? [student slot]
  (let [[day time] (nth dayMap slot)
        cnstrts (if (some? student) (student constraints) nil)
        hours (if (some? cnstrts) (day cnstrts) nil)]
    (if (and (some? student)
             (some? hours)
             (or
              (= :all hours)
              (some #{time} hours)))
      true
      false)))

(defn score-preference [student slot]
  (if (some? student)
    (let [[day _] (nth dayMap slot)
          pref (student preferences)]
      (if (some? (day pref))
        1
        0))
    0))

(defn sample [score max-depth]
  (let [students (->> constraints
                      keys
                      (concat (take (- (count dayMap) (count constraints)) (repeat nil)))
                      shuffle)]
    (loop [s students
           depth 0]
      (let [s-indexed (map-indexed (fn [idx itm] [idx itm]) s)]
        (if (some (fn [[idx item]]
                    (conflict? item idx)) s-indexed)
          (recur (shuffle s) depth)
          (let [pref (reduce
                      (fn [acc [idx item]] (+ acc (score-preference item idx)))
                      0
                      s-indexed)]
            (if (and (some? score)
                     (< pref score)
                     (< depth max-depth))
              (recur (shuffle s) (inc depth))
              s-indexed)))))
    ;; (loop [s students]
    ;;   (if (some (fn [[idx item]]
    ;;               (conflict? item idx)) s)
    ;;     (recur (shuffle s))
    ;;     s))
    ;; (let [students-indexed (map-indexed (fn [idx itm] [idx itm]) students)
    ;;       pretty (->> students-indexed
    ;;                   (map (fn [[idx st]] [st (nth dayMap idx)]))
    ;;                   (filter (fn [x] (some? (first x)))))]

    ;;   (print pretty)
    ;;   (some (fn [[idx item]]
    ;;           (conflict? item idx)) students-indexed))
    ))

(defn main [score depth]
  (let [result (sample score depth)
        preference-score (reduce
                          (fn [acc [idx item]] (+ acc (score-preference item idx)))
                          0
                          result)
        pretty (->> result
                    (map (fn [[idx st]] [st (nth dayMap idx)]))
                    (filter (fn [x] (some? (first x)))))]
    (println preference-score)
    (println pretty)))

(main 3 500)