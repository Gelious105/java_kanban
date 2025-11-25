package com.yandex.gymmaster.timetable;

import com.yandex.gymmaster.model.*;

import java.util.*;


public class Timetable {

    private final Map<DayOfWeek, TreeMap<TimeOfDay, List<TrainingSession>>> timetable;

    public Timetable() {
        timetable = new HashMap<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            timetable.put(day, new TreeMap<>());
        }
    }

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek day = trainingSession.getDayOfWeek();
        TimeOfDay time = trainingSession.getTimeOfDay();

        TreeMap<TimeOfDay, List<TrainingSession>> currentMap = timetable.get(day);
        if (!currentMap.containsKey(time)) {
            currentMap.put(time, new ArrayList<>());
        }

        currentMap.get(time).add(trainingSession);
    }

    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        TreeMap<TimeOfDay, List<TrainingSession>> currentMap = timetable.get(dayOfWeek);

        List<TrainingSession> currentDayList = new ArrayList<>();

        for (TimeOfDay time : currentMap.navigableKeySet()) {
            currentDayList.addAll(currentMap.get(time));
        }

        return currentDayList;
    }

    public List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        TreeMap<TimeOfDay, List<TrainingSession>> currentMap = timetable.get(dayOfWeek);
        List<TrainingSession> sessions = currentMap.get(timeOfDay);

        if (sessions != null) {
            return new ArrayList<>(sessions);
        } else {
            return Collections.emptyList();
        }
    }

    public List<CounterOfTrainings> getCountByCoaches() {

        Map<Coach, Integer> counters = new HashMap<>();

        // Сбор данных
        Coach keyCoach = null;
        for (TreeMap<TimeOfDay, List<TrainingSession>> currentMap : timetable.values()) {
            for (List<TrainingSession> sessions : currentMap.values()) {
                for (TrainingSession session : sessions) {
                    keyCoach = session.getCoach();
                    if (!counters.containsKey(keyCoach)) {
                        counters.put(keyCoach, 1);
                    } else {
                        counters.put(keyCoach, counters.get(keyCoach) + 1);
                    }
                }
            }
        }

        // Перевод данных в другую структуру хранения
        List<CounterOfTrainings> result = new ArrayList<>();
        for (Map.Entry<Coach, Integer> counter : counters.entrySet()) {
            result.add(new CounterOfTrainings(counter.getKey(), counter.getValue()));
        }

        // Сортировка данных
        Comparator<CounterOfTrainings> sessionsCounterComparator = (a, b) -> Integer.compare(b.getCount(), a.getCount());
        result.sort(sessionsCounterComparator);

        return result;
    }
}