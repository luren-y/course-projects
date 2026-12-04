import bcrypt

# 生成 $2a$ 前缀哈希(与 Spring Security BCryptPasswordEncoder 默认版本一致)
new_hash = bcrypt.hashpw(b"123456", bcrypt.gensalt(rounds=10, prefix=b"2a")).decode()
print("NEW_HASH_2A:", new_hash)
print("verify:", bcrypt.checkpw(b"123456", new_hash.encode()))
