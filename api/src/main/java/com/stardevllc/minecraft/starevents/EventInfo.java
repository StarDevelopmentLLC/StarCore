package com.stardevllc.minecraft.starevents;

import com.stardevllc.starlib.reflection.ReflectionHelper;
import org.bukkit.event.Event;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

public class EventInfo {
    private final Object listener; //The instance of the listener class that is registered
    private final Class<? extends Event> eventType; //The class of the event type
    private final Method method; //The method that handles the event
    
    private final Map<String, Field> eventFields = new HashMap<>(); //The map of fields that the event contains
    
    public EventInfo(Object listener, Class<? extends Event> eventType, Method method) {
        this.listener = listener;
        this.eventType = eventType;
        this.method = method;
        
        this.eventFields.putAll(ReflectionHelper.getClassFields(eventType));
    }
    
    public Object getListener() {
        return listener;
    }
    
    public Class<? extends Event> getEventType() {
        return eventType;
    }
    
    public Method getMethod() {
        return method;
    }
    
    public Map<String, Field> getEventFields() {
        return new HashMap<>(eventFields);
    }
}