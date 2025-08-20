(ns constraints)

(def constraints {:menghui {:Monday [14 15]
                            :Wednesday [14 15]}
                  :rui {:Monday [9 10]
                        :Tuesday [10]
                        :Wednesday [9 10]
                        :Thursday [10]
                        :Friday [9 10]}
                  :qilei {:Tuesday [9 10 14]
                          :Thursday [9 10 14]
                          :Friday [9]}
                  :zhihan {:Monday [11]
                           :Wednesday [11]
                           :Friday [11]}
                  :yijing {:Monday [10]
                           :Wednesday [10]
                           :Friday [10]}
                  :iris {:Monday [10 14]
                         :Wednesday [10 14]
                         :Friday [10]}
                  :abby {:Monday [9 10 11 14]
                         :Tuesday [15 16]
                         :Wednesday [9 10 11 14]
                         :Thursday [15 16]
                         :Friday [9]}
                  :xueyan {:Monday [14 15 16]
                           :Wednesday [14 15 16]}
                  :naren {:Monday :all
                          :Tuesday [9 10 11 14 15]
                          :Wednesday [9 10]
                          :Thursday [9 10 14]
                          :Friday [9 10]}
                  :xu {:Monday [9 10]
                       :Tuesday [14 15]
                       :Wednesday [9 10]
                       :Thursday [14 15]}
                  :anan {:Monday :all}
                  :andreas {:Tuesday :all
                            :Wednesday :all
                            :Thursday [13 14]
                            :Friday :all}})

(def preferences {:andreas {:Monday :all
                            :Friday :all}
                  :qilei {:Friday :all}
                  :xueyan {:Wednesday :all
                           :Thursday :all}
                  :naren {:Wednesday :all}})