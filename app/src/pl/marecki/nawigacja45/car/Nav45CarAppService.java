package pl.marecki.nawigacja45.car;

import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.car.app.CarAppService;
import androidx.car.app.Screen;
import androidx.car.app.Session;
import androidx.car.app.validation.HostValidator;

/** Android Auto: Nawigacja 45 jako aplikacja nawigacyjna (kategoria
 *  NAVIGATION), ekrany szablonowe Car App Library. */
public class Nav45CarAppService extends CarAppService {

    public Nav45CarAppService() {
    }
    @NonNull
    @Override
    public HostValidator createHostValidator() {
        return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR;
    }
    @NonNull
    @Override
    public Session onCreateSession() {
        return new Session() {
            @NonNull
            @Override
            public Screen onCreateScreen(@NonNull Intent intent) {
                return new CarScreens.HomeScreen(getCarContext());
            }
        };
    }
}
