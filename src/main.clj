(ns main
  (:require [dayMap :refer [dayMap]]
            [clojure.edn :as edn]
            [clojure.pprint :as pprint]
            [clojure.java.io :as io]))

(defn conflict? [constraints student slot]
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

(defn score-preference [preferences student slot]
  (if (some? student)
    (let [[day _] (nth dayMap slot)
          pref (student preferences)]
      (if (some? (day pref))
        1
        0))
    0))

(defn sample [constraints preferences score max-depth]
  (let [students (->> constraints
                      keys
                      (concat (take (- (count dayMap) (count constraints)) (repeat nil)))
                      shuffle)
        partial-score (partial score-preference preferences)
        partial-conflict? (partial conflict? constraints)]
    (loop [s students
           depth 0]
      (let [s-indexed (map-indexed (fn [idx itm] [idx itm]) s)]
        (if (some (fn [[idx item]]
                    (partial-conflict? item idx)) s-indexed)
          (recur (shuffle s) depth)
          (let [pref (reduce
                      (fn [acc [idx item]] (+ acc (partial-score item idx)))
                      0
                      s-indexed)]
            (if (and (some? score)
                     (< pref score)
                     (< depth max-depth))
              (recur (shuffle s) (inc depth))
              s-indexed)))))))

(defn compare-list [left right]
  (->> left
       (map-indexed (fn [idx item] (let [ridx (.indexOf right item)]
                                     (abs (- ridx idx)))))
       (map (fn [a] (Math/pow a 2)))
       (reduce +)))

(defn sample-with-previous [constraints preferences previous score max-depth]
  (let [students (->> constraints
                      keys
                      (concat (take (- (count dayMap) (count constraints)) (repeat nil)))
                      shuffle)
        partial-score (partial score-preference preferences)
        partial-conflict? (partial conflict? constraints)]
    (loop [s students
           depth 0
           best-match ##Inf
           best students]
      (if (= max-depth depth)
        [best-match (map-indexed (fn [idx itm] [idx itm]) best)]
        (let [s-indexed (map-indexed (fn [idx itm] [idx itm]) s)]
          (if (some (fn [[idx item]]
                      (partial-conflict? item idx)) s-indexed)
            (recur (shuffle s) depth best-match best)
            (let [pref (reduce
                        (fn [acc [idx item]] (+ acc (partial-score item idx)))
                        0
                        s-indexed)]
              (if (and (some? score)
                       (< pref score))
                (recur (shuffle s) depth best-match best)
                (let [compare-score (compare-list s previous)
                      new-best (if (< compare-score best-match)
                                 s
                                 best)]
                  (recur (shuffle s) (inc depth) (min compare-score best-match) new-best))))))))))

(defn make-schedule [ordering]
  (loop [ord ordering
         res {}]
    (if (empty? ord)
      res
      (let [[idx item] (first ord)
            [day time] (nth dayMap idx)]
        (recur (rest ord) (assoc-in res [day time] item))))))

(defn get-input [file]
  (let [input (slurp file)]
    (edn/read-string input)))

(defn -main
  ([input previous score depth]
   (let [{constraints :constraints
          preferences :preferences} (get-input input)
         {old :schedule} (get-input previous)
         previous (->> old
                       vals
                       (map vals)
                       (apply concat)
                       (into []))
         [best-match result] (sample-with-previous constraints preferences previous score depth)
         partial-score (partial score-preference preferences)
         preference-score (reduce
                           (fn [acc [idx item]] (+ acc (partial-score item idx)))
                           0
                           result)
         schedule (make-schedule result)]
     (println (count constraints))
     (println preference-score)
     (pprint/pprint {:score preference-score :delta best-match :schedule schedule} (io/writer "schedule.edn"))))
  ([input score depth]
   (let [{constraints :constraints
          preferences :preferences} (get-input input)
         result (sample constraints preferences score depth)
         partial-score (partial score-preference preferences)
         preference-score (reduce
                           (fn [acc [idx item]] (+ acc (partial-score item idx)))
                           0
                           result)
         schedule (make-schedule result)]
     (println (count constraints))
     (println preference-score)
     (pprint/pprint {:score preference-score :schedule schedule} (io/writer "schedule.edn"))))
  ([input check]
   (let [{constraints :constraints} (get-input input)
         {old :schedule} (get-input check)
         previous (->> old
                       vals
                       (map vals)
                       (apply concat)
                       (into []))
         partial-conflict? (partial conflict? constraints)
         p-indexed (map-indexed (fn [idx itm] [idx itm]) previous)
         result (not-any? (fn [[idx item]]
                        (partial-conflict? item idx)) p-indexed)]
     result))
  ([input]
   (-main input nil nil)))