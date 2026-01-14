// com/dictionary/dataaccess/ILoginProfileDAO.java
package com.dictionary.dataaccess;

import com.dictionary.dto.LoginProfileDTO;

public interface ILoginProfileDAO {

    LoginProfileDTO findByLoginName(String loginName);

    boolean insert(LoginProfileDTO profile);

    boolean updatePassword(String loginName, String newPassword);
}