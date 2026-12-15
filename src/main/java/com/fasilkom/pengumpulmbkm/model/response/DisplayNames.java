package com.fasilkom.pengumpulmbkm.model.response;

import com.fasilkom.pengumpulmbkm.model.users.Dosen;
import com.fasilkom.pengumpulmbkm.model.users.Users;
import lombok.experimental.UtilityClass;

/** Human-readable names for submission responses, so clients need not resolve user IDs themselves. */
@UtilityClass
class DisplayNames {

    static String of(Users user) {
        if (user == null) {
            return null;
        }
        String fullName = user.getNamaLengkap();
        return fullName == null || fullName.isBlank() ? user.getUsername() : fullName;
    }

    static String npmOf(Users user) {
        return user == null ? null : user.getNpm();
    }

        static String of(Dosen dosen) {
        return dosen == null ? null : of(dosen.getUserId());
    }
}
