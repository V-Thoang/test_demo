import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

final class DongHoGiaLap extends Clock {
    private Instant hienTai;
    private final ZoneId muiGio;

    DongHoGiaLap(Instant hienTai, ZoneId muiGio) {
        this.hienTai = hienTai;
        this.muiGio = muiGio;
    }

    synchronized void tienThoiGian(Duration khoang) { hienTai = hienTai.plus(khoang); }
    @Override public synchronized Instant instant() { return hienTai; }
    @Override public ZoneId getZone() { return muiGio; }
    @Override public Clock withZone(ZoneId zone) { return new DongHoGiaLap(instant(), zone); }
}
