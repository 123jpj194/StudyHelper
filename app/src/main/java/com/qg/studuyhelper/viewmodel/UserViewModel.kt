package com.qg.studuyhelper.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.qg.studuyhelper.data.AppDatabase
import com.qg.studuyhelper.data.model.User
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 用户ViewModel
 */
class UserViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = AppDatabase.getDatabase(application)
    private val userDao = database.userDao()
    
    private val _loginResult = MutableLiveData<LoginResult>()
    val loginResult: LiveData<LoginResult> = _loginResult
    
    // 当前登录用户
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser
    
    // 默认城市
    private val _defaultCity = MutableStateFlow<String>("北京")
    val defaultCity: StateFlow<String> = _defaultCity
    
    sealed class LoginResult {
        object Success : LoginResult()
        data class Error(val message: String) : LoginResult()
        object Loading : LoginResult()
    }
    
    fun register(username: String, password: String, email: String?, callback: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                // 验证输入
                if (username.isBlank()) {
                    callback(false, "用户名不能为空")
                    return@launch
                }
                if (password.isBlank()) {
                    callback(false, "密码不能为空")
                    return@launch
                }
                if (password.length < 6) {
                    callback(false, "密码长度不能少于6位")
                    return@launch
                }
                
                // 检查用户名是否已存在
                val existingUser = userDao.getUserByUsername(username)
                if (existingUser != null) {
                    callback(false, "用户名已存在")
                    return@launch
                }
                
                // 注册用户
                val user = User(username = username, password = password, email = email)
                userDao.insertUser(user)
                callback(true, "注册成功")
            } catch (e: Exception) {
                e.printStackTrace()
                callback(false, "注册失败：${e.message}")
            }
        }
    }
    
    fun login(username: String, password: String) {
        viewModelScope.launch {
            try {
                // 验证输入
                if (username.isBlank()) {
                    _loginResult.value = LoginResult.Error("用户名不能为空")
                    return@launch
                }
                if (password.isBlank()) {
                    _loginResult.value = LoginResult.Error("密码不能为空")
                    return@launch
                }
                
                _loginResult.value = LoginResult.Loading
                
                // 登录验证
                val user = userDao.login(username, password)
                if (user != null) {
                    _currentUser.value = user
                    _loginResult.value = LoginResult.Success
                } else {
                    _loginResult.value = LoginResult.Error("用户名或密码错误")
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _loginResult.value = LoginResult.Error("登录失败：${e.message}")
            }
        }
    }
    
    /**
     * 退出登录
     */
    fun logout() {
        _currentUser.value = null
        _defaultCity.value = "北京"
    }
    
    /**
     * 修改用户名
     */
    fun updateUsername(newUsername: String) {
        viewModelScope.launch {
            try {
                val currentUser = _currentUser.value
                if (currentUser != null) {
                    val updatedUser = currentUser.copy(username = newUsername)
                    userDao.updateUser(updatedUser)
                    _currentUser.value = updatedUser
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * 修改密码
     */
    fun updatePassword(oldPassword: String, newPassword: String): Boolean {
        val currentUser = _currentUser.value
        if (currentUser == null) return false
        
        // 验证原密码
        if (currentUser.password != oldPassword) {
            return false
        }
        
        viewModelScope.launch {
            try {
                val updatedUser = currentUser.copy(password = newPassword)
                userDao.updateUser(updatedUser)
                _currentUser.value = updatedUser
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        
        return true
    }
    
    /**
     * 设置默认城市
     */
    fun setDefaultCity(city: String) {
        _defaultCity.value = city
    }
}
