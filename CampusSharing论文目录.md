1 绪论
    1.1 研究目的及背景
    1.2 研究现状
2 开发工具和平台
    2.1 开发性知识及技术简介
        2.1.1 SpringBoot 框架概述
            SpringBoot是一个基于Spring框架的快速开发框架，它提供了自动配置、嵌入式Web服务器、starter依赖等功能，简化了Spring应用的开发和部署。本项目使用SpringBoot作为后端核心框架，实现了RESTful API、AOP日志、全局异常处理等功能。
        2.1.2 MyBatis Plus 框架概述
            MyBatis Plus是一个基于MyBatis的增强工具，它提供了代码生成器、条件构造器、分页插件等功能，简化了数据库操作。本项目使用MyBatis Plus实现了数据库的增删改查、分页查询、条件查询等功能。
        2.1.3 Vue 3 框架概述
            Vue 3是一个渐进式JavaScript框架，它提供了组合式API、响应式系统、虚拟DOM等功能，适用于构建单页应用。本项目管理端使用Vue 3实现了用户管理、资料管理、分类管理等功能。
        2.1.4 TypeScript 概述
            TypeScript是JavaScript的超集，它提供了静态类型检查、接口、泛型等功能，提高了代码的可维护性和可读性。本项目管理端使用TypeScript实现了类型安全的代码开发。
        2.1.5 Vite 构建工具概述
            Vite是一个现代前端构建工具，它提供了快速的冷启动、热模块替换、按需编译等功能，提高了前端开发效率。本项目管理端使用Vite作为构建工具，实现了高效的前端开发和构建。
        2.1.6 Tailwind CSS 概述
            Tailwind CSS是一个实用优先的CSS框架，它提供了大量的工具类，简化了CSS的编写和维护。本项目管理端使用Tailwind CSS实现了现代化的UI设计。
        2.1.7 MySQL 数据库
            MySQL是一个开源的关系型数据库管理系统，它提供了高性能、可靠性、安全性等特性，适用于各种规模的应用。本项目使用MySQL存储用户信息、资料信息、分类信息、标签信息等数据。
        2.1.8 Redis 缓存
            Redis是一个开源的内存数据库，它提供了键值存储、发布订阅、事务等功能，适用于缓存、会话管理、消息队列等场景。本项目使用Redis实现了验证码缓存、JWT令牌缓存等功能。
        2.1.9 JWT 认证技术
            JWT（JSON Web Token）是一种基于JSON的开放标准，用于在各方之间安全地传输信息。本项目使用JWT实现了用户认证和权限管理，确保了API的安全性。
        2.1.10 微信小程序开发概述
            微信小程序是一种不需要下载安装即可使用的应用，它提供了丰富的API和组件，适用于各种场景。本项目微信小程序端实现了用户登录、资料浏览、资料上传、评论互动等功能。
        2.1.11 Echarts 可视化库概述
            Echarts是一个基于JavaScript的开源可视化图表库，它   。本项目管理端使用Echarts实现了数据统计图表，包括用户增长趋势、资料上传统计、标签使用情况和分类分布情况等。
    2.2 开发环境及工具
        2.2.1 后端开发环境
            - IDE：IntelliJ IDEA 2025.2.5
            - JDK：17
            - Maven：3.9.8
            - SpringBoot：3.3.4
            - MyBatis Plus：3.5.5
            - MySQL：8.0.33
            - Redis：7.2.5
        2.2.2 管理端开发环境
            - IDE：Visual Studio Code 1.95.1
            - Node.js：18.20.4
            - Vue：3.5.13
            - TypeScript：5.6.3
            - Vite：6.0.5
            - Tailwind CSS：4.0.0
            - Echarts：6.0.0
        2.2.3 微信小程序开发环境
            - IDE：微信开发者工具 Stable 1.06.2410290
            - 微信小程序基础库：2.37.5
            - 微信小程序API Promise化：miniprogram-api-promise
3 系统分析
    3.1 可行性分析
        3.1.1 技术性可行性
        本系统后端选用SpringBoot框架，通过其自动配置和起步依赖简化开发流程，提高效率，并轻松整合MyBatis Plus和MySQL，实现高效的数据交互和持久化存储。Redis缓存的引入有效提升了系统响应速度，减轻了数据库压力。JWT认证技术确保了API的安全性，支持多端统一认证。管理端采用Vue 3+TypeScript+Vite技术栈，结合Tailwind CSS实现了现代化的UI设计，Echarts可视化库提供了丰富的数据统计图表，便于管理员直观了解系统运行状态。微信小程序端使用原生开发，结合微信API Promise化封装，提高了开发效率和用户体验。综上，技术选型合理可行，能够支撑系统的开发和维护。
        3.1.2 操作可行性
        本系统设计遵循易于操作、简洁直观的原则，确保用户友好性。管理端提供了清晰的数据统计面板和功能模块，管理员可以轻松进行用户管理、资料审核、分类管理等操作。微信小程序端采用了熟悉的移动端设计风格，用户可以便捷地进行资料上传、搜索浏览、评论互动、下载收藏等操作。系统为不同角色用户提供了清晰的数据展示和简洁的操作流程，便于快速上手使用。同时，系统还提供了详细的操作指引和反馈机制，确保用户能够顺利完成各项操作。
        3.1.3 经济可行性
        开发方面，系统基于开源框架与免费工具构建，降低了开发成本。SpringBoot、MyBatis Plus、Vue 3、TypeScript、Vite、Tailwind CSS、Echarts等核心技术均为开源免费，MySQL和Redis也提供了免费的社区版本。对于用户而言，使用该系统无需额外付费购买软件或硬件设施，只需通过微信小程序即可访问。系统上线运行后，能够促进校园资源的共享和合理利用，减少资源浪费，提升学生的学习效率和资源获取能力，长期来看能产生积极的经济效益和社会效益。
        3.1.4 社会可行性
        本系统符合校园资源共享的需求趋势，有助于促进校园资源的合理利用和共享，减少资源浪费。通过系统，学生可以便捷地获取和分享学习资料、实践经验等资源，提升学习效率和综合素质。同时，系统还提供了反馈和举报机制，确保资源的质量和合法性，营造良好的资源共享环境。在校园数字化建设进程中，为校园资源管理提供了信息化解决方案，可被广大师生接受和应用，对推动校园资源共享理念的普及和发展有着积极的社会意义与价值。
    3.2 系统功能分析
        3.2.1 后端服务功能分析
        3.2.2 管理端功能分析
        3.2.3 微信小程序端功能分析
    3.3 性能需求分析
        为确保CampusSharing系统的良好用户体验与稳健运行，结合项目实际情况，制定如下性能需求：
        （1）页面设计简洁直观，操作流畅：系统各功能模块界面布局符合用户操作习惯和思维逻辑，管理端数据统计面板突出显示关键信息，导航分类清晰易查找；微信小程序端采用熟悉的移动端设计风格，功能入口一目了然。简化操作流程，减少不必要的信息输入和交互，例如资料上传时提供清晰的进度提示，搜索功能支持实时联想，提升用户操作效率。
        （2）系统响应迅速，运行稳定：用户进行资料上传、搜索浏览、评论互动等简单操作时，系统应在1-3秒内做出响应并显示结果；进行复杂或大数据量的查询操作（如全站资源搜索、统计数据生成），响应时间不超过5秒。对于耗时超过5秒的操作（如大型文件上传、批量处理），系统应提供明确的进度提示，避免用户等待焦虑。
        （3）数据准确性与完整性：系统严格验证用户输入数据的合法性和准确性，对资料标题、分类、标签等关键信息进行格式校验和完整性检查。数据计算采用精确算法，确保统计数据、下载次数、收藏数量等信息的准确性。数据库设计遵循规范化原则，通过外键约束、事务管理等机制保障数据完整性。
        （4）系统适应性强，可靠性高：管理端页面采用响应式设计，可灵活适配不同尺寸的显示设备；微信小程序端兼容主流微信版本和不同型号的移动设备。系统具备良好的容错能力和故障恢复机制，出现异常时能够友好提示用户并记录日志，故障恢复时间不超过4小时。支持系统平滑升级和功能扩充，便于后续业务扩展。
        （5）并发处理能力：系统能够支持同时在线用户数不低于500人，高峰期（如下课时段）并发访问时仍能保持稳定运行。对于热点资源的访问，通过Redis缓存机制减轻数据库压力，提升系统并发处理能力。
        （6）数据安全性：系统采用JWT认证机制保障用户身份安全，密码使用MD5加密存储。对敏感数据进行加密传输和存储，防止数据泄露。实现细粒度的权限控制，确保不同角色用户只能访问授权范围内的功能和数据。
4 系统设计
    4.1 系统结构设计
        4.1.1 整体架构设计
        4.1.2 后端架构设计
        4.1.3 前端架构设计
    4.2 系统主要功能设计
        4.2.1 用户认证功能设计
        4.2.2 资料管理功能设计
        4.2.3 分类管理功能设计
        4.2.4 标签管理功能设计
        4.2.5 评论管理功能设计
        4.2.6 收藏功能设计
        4.2.7 反馈管理功能设计
        4.2.8 举报管理功能设计
        4.2.9 通知管理功能设计
    4.3 数据库设计
        4.3.1 数据库概念模型
        本系统的数据库实体关系（ER图）用文字符号表示如下：
        
        1. 用户(User)与资料(Material)：
           User [1] -----[上传]------ [N] Material
           说明：一个用户可以上传多个资料，一个资料只能由一个用户上传
        
        3. 用户(User)与标签(Tag)：
           User [1] -----[创建]------ [N] Tag
           说明：一个用户可以创建多个标签，一个标签只能由一个用户创建
        
        4. 资料(Material)与分类(Category)：
           Material [N] -----[属于]------ [1] Category
           说明：一个资料只能属于一个分类，一个分类可以包含多个资料
        
        5. 资料(Material)与标签(Tag)：
           Material [N] -----[多对多]------ [N] Tag
           中间表：MaterialTag
           说明：一个资料可以有多个标签，一个标签可以被多个资料使用
        
        6. 用户(User)与评论(Comment)：
           User [1] -----[发表]------ [N] Comment
           说明：一个用户可以发表多个评论，一个评论只能由一个用户发表
        
        7. 资料(Material)与评论(Comment)：
           Material [1] -----[包含]------ [N] Comment
           说明：一个资料可以有多个评论，一个评论只能属于一个资料
        
        8. 评论(Comment)与评论(Comment)：
           Comment [1] -----[回复]------ [N] Comment
           说明：一个评论可以有多个回复，一个回复只能有一个父评论
        
        9. 用户(User)与下载(Download)：
           User [1] -----[下载]------ [N] Download
           说明：一个用户可以下载多个资料，一个下载记录只能属于一个用户
        
        10. 资料(Material)与下载(Download)：
            Material [1] -----[被下载]------ [N] Download
            说明：一个资料可以被多个用户下载，一个下载记录只能对应一个资料
        
        11. 用户(User)与收藏(Favorite)：
            User [1] -----[收藏]------ [N] Favorite
            说明：一个用户可以收藏多个资料，一个收藏记录只能属于一个用户
        
        12. 资料(Material)与收藏(Favorite)：
            Material [1] -----[被收藏]------ [N] Favorite
            说明：一个资料可以被多个用户收藏，一个收藏记录只能对应一个资料
        
        13. 用户(User)与反馈(Feedback)：
            User [1] -----[提交]------ [N] Feedback
            说明：一个用户可以提交多个反馈，一个反馈只能由一个用户提交
        
        14. 资料(Material)与反馈(Feedback)：
            Material [1] -----[被反馈]------ [N] Feedback
            说明：一个资料可以被多个用户反馈，一个反馈只能对应一个资料
        
        15. 用户(User)与反馈(Feedback)：
            User [1] -----[处理]------ [N] Feedback
            说明：一个管理员可以处理多个反馈，一个反馈只能由一个管理员处理
        
        16. 用户(User)与举报(Report)：
            User [1] -----[提交]------ [N] Report
            说明：一个用户可以提交多个举报，一个举报只能由一个用户提交
        
        17. 用户(User)与举报(Report)：
            User [1] -----[被举报]------ [N] Report
            说明：一个用户可以被多个用户举报，一个举报只能对应一个被举报用户
        
        18. 资料(Material)与举报(Report)：
            Material [1] -----[被举报]------ [N] Report
            说明：一个资料可以被多个用户举报，一个举报只能对应一个被举报资料
        
        19. 评论(Comment)与举报(Report)：
            Comment [1] -----[被举报]------ [N] Report
            说明：一个评论可以被多个用户举报，一个举报只能对应一个被举报评论
        
        20. 用户(User)与举报(Report)：
            User [1] -----[处理]------ [N] Report
            说明：一个管理员可以处理多个举报，一个举报只能由一个管理员处理
        
        21. 分类(Category)与分类(Category)：
            Category [1] -----[包含]------ [N] Category
            说明：一个分类可以有多个子分类，一个子分类只能有一个父分类
        
        22. 用户(User)与通知(Notification)：
            User [1] -----[接收]------ [N] Notification
            说明：一个用户可以接收多个通知，一个通知可以发送给多个用户
        
        23. 用户(User)与通知(Notification)：
            User [1] -----[发送]------ [N] Notification
            说明：一个用户可以发送多个通知，一个通知只能由一个用户发送
        
        24. 资料(Material)与通知(Notification)：
            Material [1] -----[关联]------ [N] Notification
            说明：一个资料可以关联多个通知，一个通知只能关联一个资料
        4.3.2 数据库物理模型
        基于已确定的概念模型，将其转换为逻辑模型。逻辑模型是对概念模型的具体化，主要是将概念模型中的实体与关系映射成相应的表或表的外键，并删除冗余数据。
        
        在转换过程中，将用户通过role字段（0-普通用户，1-管理员）进行权限区分；在资料(Material)、评论(Comment)、下载(Download)、收藏(Favorite)、反馈(Feedback)、举报(Report)、通知(Notification)等实体中加入用户ID关联用户实体；资料(Material)加入分类ID关联分类(Category)；评论(Comment)加入父评论ID实现评论回复功能；分类(Category)加入父分类ID实现多级分类结构。
        
        对于多对多关系，如资料(Material)与标签(Tag)，创建了中间表material_tag来维护两者之间的关联；对于一对一关系，如用户与个人信息，直接在user表中扩展字段实现。
        
        设计物理模型时，考虑了数据的组织方式、硬件环境和MySQL数据库特性。采用InnoDB存储引擎，支持事务和外键约束，确保数据完整性和一致性；合理设计索引，如在频繁查询的字段（如用户ID、资料ID、分类ID等）上创建索引，提高查询效率；对大字段（如资料描述、评论内容等）采用合适的数据类型，平衡存储空间和查询性能。
        
        物理模型设计完成后，生成SQL脚本来创建数据库结构，并根据实际需求调整和优化，确保最佳性能。本项目利用MyBatis Plus的代码生成器生成实体类、Mapper接口和XML映射文件，实现了数据库操作的自动化，提高了开发效率和代码质量。
    4.4 接口设计
        4.4.1 RESTful API 设计原则
        本系统的接口设计遵循RESTful规范，并采用HTTP协议。在URL路径的设计过程中，遵循语义化的准则，确保路径能清晰表明操作的对象和动作。
        
        同时，在请求方法的设计上，遵循CRUD原则：
        - GET方法用于读取数据，如获取资料列表、用户信息等
        - POST方法用于新增数据，如上传资料、发表评论等
        - PUT/PATCH方法用于更新数据，如修改用户信息、更新资料状态等
        - DELETE方法用于删除数据，如删除评论、取消收藏等
        
        语义化URL路径设计，清晰表达操作的对象和动作，如/api/material/list表示获取资料列表，/api/user/login表示用户登录操作。
        
        前后端数据交互主要采用JSON格式，包含状态码、提示信息和数据内容。状态码遵循HTTP标准，如200表示成功，400表示请求参数错误，401表示未授权，500表示服务器内部错误。
        
        对于文件上传等特殊业务场景，采用FormData格式进行数据传输，能与HTML表单元素完美契合，自动收集表单数据。
        
        接口设计考虑了安全性，采用JWT令牌进行身份认证，对敏感接口添加权限验证，确保系统数据安全。
        
        4.4.2 主要接口设计
        本系统的接口分为管理员接口（/admin）和普通用户/微信小程序接口（/api）两个模块，主要接口设计如下：
        
        （1）用户认证与授权模块
        
        | 功能说明 | 路径 | 请求方式 | 请求参数 | 返回值 |
        | --- | --- | --- | --- | --- |
        | 用户登录认证，获取JWT令牌 | /api/user/login | POST | username:字符串（用户名）, password:字符串（密码）, loginType:整数（登录类型） | code：200<br>message：登录成功<br>data:{token:字符串, userInfo:用户信息对象} |
        | 用户注册账号 | /api/user/register | POST | username:字符串（用户名）, password:字符串（密码）, email:字符串（邮箱） | code：200<br>message：注册成功 |
        | 发送验证码到用户邮箱 | /api/user/send-email-code | POST | email:字符串（邮箱地址） | code：200<br>message：验证码发送成功 |
        | 通过验证码重置密码 | /api/user/reset-password | POST | username:字符串（用户名）, email:字符串（邮箱）, code:字符串（验证码）, newPassword:字符串（新密码） | code：200<br>message：密码重置成功 |
        | 用户退出登录 | /api/user/logout | POST | 无 | code：200<br>message：退出成功 |
        | 管理员登录认证 | /admin/login | POST | username:字符串（管理员用户名）, password:字符串（管理员密码） | code：200<br>message：登录成功<br>data:{token:字符串, userInfo:管理员信息对象} |
        | 微信小程序用户登录 | /api/wechat/login | POST | code:字符串（微信临时登录凭证） | code：200<br>message：登录成功<br>data:{token:字符串, userInfo:用户信息对象} |
        
        （2）资料管理模块
        
        | 功能说明 | 路径 | 请求方式 | 请求参数 | 返回值 |
        | --- | --- | --- | --- | --- |
        | 获取热门资料列表（按浏览和下载次数排序） | /api/material/hot | GET | limit:整数（数量限制，默认10） | code：200<br>message：操作成功<br>data:[资料对象列表] |
        | 获取最新上传的资料列表 | /api/material/latest | GET | limit:整数（数量限制，默认20） | code：200<br>message：操作成功<br>data:[资料对象列表] |
        | 根据分类ID获取资料列表 | /api/material/category/{categoryId} | GET | categoryId:整数（分类ID） | code：200<br>message：操作成功<br>data:[资料对象列表] |
        | 获取资料详细信息 | /api/material/detail/{id} | GET | id:整数（资料ID） | code：200<br>message：操作成功<br>data:资料对象 |
        | 根据关键词搜索资料 | /api/material/search | GET | keyword:字符串（搜索关键词） | code：200<br>message：操作成功<br>data:[资料对象列表] |
        | 增加资料浏览次数 | /api/material/view/{id} | POST | id:整数（资料ID） | code：200<br>message：增加浏览次数成功 |
        | 上传资料文件 | /api/material/upload | POST | file:文件（上传的文件） | code：200<br>message：上传成功<br>data:{fileUrl:字符串} |
        | 添加新资料 | /api/material | POST | title:字符串（标题）, description:字符串（简介）, cover:字符串（封面URL）, fileUrl:字符串（文件URL）, categoryId:整数（分类ID）, tagIds:数组（标签ID列表）, isPublic:整数（是否公开） | code：200<br>message：添加成功<br>data:资料对象 |
        | 更新资料信息 | /api/material/update | PUT | id:整数（资料ID）, title:字符串（标题）, description:字符串（简介）, cover:字符串（封面URL）, categoryId:整数（分类ID）, tagIds:数组（标签ID列表）, isPublic:整数（是否公开） | code：200<br>message：更新成功<br>data:资料对象 |
        | 删除资料（单个或批量） | /api/material/delete/{materialId} | DELETE | materialId:整数或整数数组（资料ID） | code：200<br>message：删除成功 |
        | 获取用户上传的资料列表 | /api/material/user/{userId} | GET | userId:整数（用户ID） | code：200<br>message：操作成功<br>data:[资料对象列表] |
        | 审核用户上传的资料 | /admin/material/review | PUT | id:整数（资料ID）, reviewStatus:整数（审核状态：1通过，2驳回） | code：200<br>message：审核成功 |
        | 管理员获取所有资料列表 | /admin/material | GET | page:整数（页码）, size:整数（每页数量）, keyword:字符串（搜索关键词） | code：200<br>message：操作成功<br>data:分页资料列表 |
        
        （3）分类与标签模块
        
        | 功能说明 | 路径 | 请求方式 | 请求参数 | 返回值 |
        | --- | --- | --- | --- | --- |
        | 获取分类列表 | /api/category/list | GET | 无 | code：200<br>message：操作成功<br>data:[分类对象列表] |
        | 管理员添加分类 | /admin/category | POST | name:字符串（分类名称）, parentId:整数（父分类ID，0为顶级分类） | code：200<br>message：添加成功<br>data:分类对象 |
        | 管理员更新分类 | /admin/category | PUT | id:整数（分类ID）, name:字符串（分类名称）, parentId:整数（父分类ID） | code：200<br>message：更新成功<br>data:分类对象 |
        | 管理员删除分类 | /admin/category | DELETE | id:整数（分类ID） | code：200<br>message：删除成功 |
        | 获取标签列表 | /api/tag/list | GET | 无 | code：200<br>message：操作成功<br>data:[标签对象列表] |
        | 获取热门标签列表 | /api/tag/hot | GET | limit:整数（数量限制，默认10） | code：200<br>message：操作成功<br>data:[标签对象列表] |
        | 根据分类ID获取标签列表 | /api/tag/by-category/{categoryId} | GET | categoryId:整数（分类ID） | code：200<br>message：操作成功<br>data:[标签对象列表] |
        | 根据用户ID获取标签列表 | /api/tag/user/{userId} | GET | userId:整数（用户ID） | code：200<br>message：操作成功<br>data:[标签对象列表] |
        | 新增标签 | /api/tag/add | POST | name:字符串（标签名称，必填）, create_user_id:整数（创建人ID，必填）, status:整数（状态：0-启用，1-禁用，可选） | code：200<br>message：新增成功 |
        | 获取标签详情 | /api/tag/{id} | GET | id:整数（标签ID） | code：200<br>message：查询成功<br>data:标签对象 |
        | 管理员添加标签 | /admin/tag | POST | name:字符串（标签名称） | code：200<br>message：添加成功<br>data:标签对象 |
        | 管理员更新标签 | /admin/tag | PUT | id:整数（标签ID）, name:字符串（标签名称） | code：200<br>message：更新成功<br>data:标签对象 |
        | 管理员删除标签 | /admin/tag | DELETE | id:整数（标签ID） | code：200<br>message：删除成功 |
        | 为资料添加标签关联 | /api/material/Mtags | POST | materialId:整数（资料ID）, tagId:数组（标签ID列表） | code：200<br>message：关联成功 |
        | 更新资料标签关联 | /api/material/UpdateMtags | PUT | materialId:整数（资料ID）, tagId:数组（标签ID列表） | code：200<br>message：更新成功 |
        | 删除资料标签关联 | /api/material/Mtags/{materialId}/{tagIds} | DELETE | materialId:整数（资料ID）, tagIds:数组（标签ID列表） | code：200<br>message：删除成功 |
        | 获取资料的标签列表 | /api/material/Mtags/{id} | GET | id:整数（资料ID） | code：200<br>message：操作成功<br>data:[标签对象列表] |
        
        （4）评论与互动模块
        
        | 功能说明 | 路径 | 请求方式 | 请求参数 | 返回值 |
        | --- | --- | --- | --- | --- |
        | 添加资料评论 | /api/comment/add | POST | materialId:整数（资料ID）, content:字符串（评论内容）, parentId:整数（父评论ID，0为一级评论） | code：200<br>message：评论成功<br>data:评论对象 |
        | 获取资料评论列表 | /api/comment/list | GET | materialId:整数（资料ID）, page:整数（页码）, size:整数（每页数量） | code：200<br>message：操作成功<br>data:分页评论列表 |
        | 删除评论 | /api/comment/delete | DELETE | id:整数（评论ID） | code：200<br>message：删除成功 |
        | 添加资料到收藏 | /api/favorite/add | POST | materialId:整数（资料ID） | code：200<br>message：收藏成功 |
        | 获取用户收藏列表 | /api/favorite/list | GET | page:整数（页码）, size:整数（每页数量） | code：200<br>message：操作成功<br>data:分页收藏列表 |
        | 取消资料收藏 | /api/favorite/delete | DELETE | materialId:整数（资料ID） | code：200<br>message：取消收藏成功 |
        
        （5）下载与统计模块
        
        | 功能说明 | 路径 | 请求方式 | 请求参数 | 返回值 |
        | --- | --- | --- | --- | --- |
        | 记录资料下载信息 | /api/download/add | POST | materialId:整数（资料ID） | code：200<br>message：下载成功 |
        | 管理员获取下载记录 | /admin/download/list | GET | page:整数（页码）, size:整数（每页数量）, userId:整数（用户ID）, materialId:整数（资料ID） | code：200<br>message：操作成功<br>data:分页下载记录列表 |
        | 管理员获取系统统计数据 | /admin/count | GET | 无 | code：200<br>message：操作成功<br>data:统计数据对象 |
        | 获取用户相关统计数据 | /api/count | GET | userId:整数（用户ID） | code：200<br>message：操作成功<br>data:用户统计数据对象 |
        
        （6）反馈与举报模块
        
        | 功能说明 | 路径 | 请求方式 | 请求参数 | 返回值 |
        | --- | --- | --- | --- | --- |
        | 用户提交反馈信息 | /api/feedback/add | POST | materialId:整数（资料ID）, content:字符串（反馈内容）, contactInfo:字符串（联系方式） | code：200<br>message：反馈提交成功 |
        | 管理员获取反馈列表 | /admin/feedback/list | GET | page:整数（页码）, size:整数（每页数量）, status:整数（处理状态） | code：200<br>message：操作成功<br>data:分页反馈列表 |
        | 管理员处理用户反馈 | /admin/feedback | PUT | id:整数（反馈ID）, status:整数（处理状态）, handleResult:字符串（处理结果） | code：200<br>message：处理成功 |
        | 用户提交举报信息 | /api/report/add | POST | reportedUserId:整数（被举报用户ID）, materialId:整数（被举报资料ID）, commentId:整数（被举报评论ID）, reason:整数（举报原因）, description:字符串（举报描述） | code：200<br>message：举报提交成功 |
        | 管理员获取举报列表 | /admin/report/list | GET | page:整数（页码）, size:整数（每页数量）, status:整数（处理状态） | code：200<br>message：操作成功<br>data:分页举报列表 |
        | 管理员处理举报 | /admin/report | PUT | id:整数（举报ID）, status:整数（处理状态）, handleResult:字符串（处理结果） | code：200<br>message：处理成功 |
        
        （7）通知管理模块
        
        | 功能说明 | 路径 | 请求方式 | 请求参数 | 返回值 |
        | --- | --- | --- | --- | --- |
        | 获取用户通知列表 | /api/notification/list | GET | page:整数（页码）, size:整数（每页数量） | code：200<br>message：操作成功<br>data:分页通知列表 |
        | 标记通知为已读 | /api/notification/read | PUT | id:整数（通知ID） | code：200<br>message：标记成功 |
        
        （8）文件上传模块
        
        | 功能说明 | 路径 | 请求方式 | 请求参数 | 返回值 |
        | --- | --- | --- | --- | --- |
        | 管理员上传文件 | /admin/file/upload | POST | file:文件（上传的文件） | code：200<br>message：上传成功<br>data:{fileUrl:字符串} |
        
        以上接口表格详细展示了系统的主要接口设计，包含了功能说明、路径、请求方式、请求参数和返回值，便于前后端开发人员协作和接口测试。
    4.5 代码风格设计
        本系统采用统一规范的代码风格设计，确保代码的可读性、可维护性和一致性。后端Java代码遵循阿里巴巴Java开发规范，采用驼峰命名法，类名使用大驼峰，方法名和变量名使用小驼峰；利用Lombok注解简化实体类，减少样板代码；采用清晰的三层架构（Controller-Service-Mapper），各层职责明确，层次分明；注释采用Javadoc规范，对类、方法、参数和返回值进行详细说明，便于团队协作和后续维护。前端代码使用ESLint+Prettier进行代码检查和格式化，Vue组件采用单文件组件，组件名使用PascalCase，方法和变量名使用camelCase；TypeScript代码严格遵循类型定义规范，确保类型安全。微信小程序代码遵循微信官方推荐风格，页面文件结构清晰，逻辑分离，变量命名简洁明了。数据库设计遵循命名规范，表名和字段名采用下划线命名法，表名使用单数形式，字段名准确表达字段含义；SQL语句格式化统一，便于阅读和维护。代码提交采用GitFlow工作流，提交信息清晰描述修改内容，便于版本管理和问题追踪。
        4.6 界面风格设计
        CampusSharing校园资料共享平台的界面设计主要从以下四个方面考虑：
        
        （1）整体布局：采用响应式设计适配不同设备。管理端使用左侧侧边栏、顶部导航栏和主内容区的传统布局，侧边栏提供功能模块入口，顶部导航栏显示系统名称、用户信息和通知中心。微信小程序端采用底部导航栏、顶部标题栏和主内容区的布局，底部设置首页、分类、上传、互动、个人中心五个功能入口。整体布局简洁清晰，符合用户操作习惯。
        
        （2）色彩搭配：选择蓝色作为主色调，体现专业可靠的感觉。背景色使用浅灰色，营造沉稳简洁的氛围。管理端通过蓝色与灰色的深浅对比突出关键操作区域，增强专业感。微信小程序端在蓝色主色调基础上加入清新辅助色，提升亲和力，符合校园用户审美。整体色彩搭配和谐统一，避免使用过于鲜艳刺眼的颜色。
        
        （3）交互风格：为按钮、数据展示卡片和列表项添加动态效果。管理端支持鼠标悬停变色和阴影增强，数据可视化图表支持点击和拖拽交互。微信小程序端针对移动端特点优化，按钮点击区域充足，操作流程简洁，支持长按收藏、左滑删除等快捷操作，搜索功能支持实时联想。这些交互效果引导用户操作，增加动态感和视觉反馈。
        
        （4）视觉元素：字体采用简洁统一的风格。管理端使用无衬线字体，微信小程序端遵循微信官方字体规范。字体大小根据元素重要性调整，标题字体粗大突出主题，正文字体适中便于阅读，重要数据使用醒目样式。图标设计简洁统一，资料展示采用卡片式设计，包含封面图、标题、简介等关键信息。数据可视化使用Echarts图表库，样式简洁美观，数据展示直观。
5 系统主要功能的实现
    5.1 用户认证与权限管理功能实现
    5.2 资料上传与管理功能实现
    5.3 分类与标签管理功能实现
    5.4 搜索与浏览功能实现
    5.5 评论与互动功能实现
    5.6 下载与收藏功能实现
    5.7 反馈与举报功能实现
    5.8 通知管理功能实现
    5.9 个人中心功能实现
6 系统测试
    6.1 测试目的
    6.2 功能模块测试
        6.2.1 用户认证与权限管理测试
        6.2.2 资料上传与管理测试
        6.2.3 分类与标签管理测试
        6.2.4 搜索与浏览功能测试
        6.2.5 评论与互动功能测试
        6.2.6 下载与收藏功能测试
        6.2.7 反馈与举报功能测试
        6.2.8 通知管理功能测试
    6.3 性能测试
    6.4 测试总结
7 总结与展望