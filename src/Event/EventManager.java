package event;

import java.util.ArrayList;
import java.util.List;

/** Quản lý đăng ký và gửi thông báo cho các listener. */
public class EventManager {
    private final List<EventListener> listeners = new ArrayList<>();

    public void subscribe(EventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void unsubscribe(EventListener listener) {
        listeners.remove(listener);
    }

    public void publish(ShopEvent event) {
        if (event == null) return;

        for (EventListener listener : new ArrayList<>(listeners)) {
            listener.onEvent(event);
        }
    }
}