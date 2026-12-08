-- 운명연구소 MySQL 테이블 생성문 (엔티티에서 Hibernate 로 생성, 2026-12-01)
-- 실제 서버는 spring.jpa.hibernate.ddl-auto=update 로 자동 생성한다. 참고·보고서용.

    create table fortune_reading (
        fortune_year integer not null,
        created_at datetime(6) not null,
        id bigint not null auto_increment,
        member_id bigint not null,
        section varchar(20) not null,
        model varchar(50) not null,
        content varchar(4000) not null,
        primary key (id)
    ) engine=InnoDB;

    create table friend_group (
        created_at datetime(6) not null,
        id bigint not null auto_increment,
        owner_id bigint not null,
        invite_code varchar(9) not null,
        name varchar(20) not null,
        primary key (id)
    ) engine=InnoDB;

    create table group_member (
        group_id bigint not null,
        id bigint not null auto_increment,
        joined_at datetime(6) not null,
        member_id bigint not null,
        primary key (id)
    ) engine=InnoDB;

    create table group_record (
        average_score integer not null,
        member_count integer not null,
        group_id bigint not null,
        id bigint not null auto_increment,
        member_id bigint not null,
        saved_at datetime(6) not null,
        primary key (id)
    ) engine=InnoDB;

    create table gunghap (
        branch_score integer not null,
        day_master_score integer not null,
        my_day varchar(2) not null,
        my_hour varchar(2),
        my_month varchar(2) not null,
        my_year varchar(2) not null,
        ohaeng_score integer not null,
        partner_day varchar(2) not null,
        partner_hour varchar(2),
        partner_month varchar(2) not null,
        partner_solar_birth_date date not null,
        partner_year varchar(2) not null,
        saved_to_records bit not null,
        total_score integer not null,
        created_at datetime(6) not null,
        id bigint not null auto_increment,
        member_id bigint not null,
        partner_birth_text varchar(10) not null,
        partner_birth_time varchar(10),
        partner_calendar_type varchar(10) not null,
        partner_gender varchar(10) not null,
        relation varchar(10) not null,
        partner_name varchar(20) not null,
        primary key (id)
    ) engine=InnoDB;

    create table interpretation (
        id bigint not null auto_increment,
        code varchar(20) not null,
        category varchar(30) not null,
        content varchar(500) not null,
        primary key (id)
    ) engine=InnoDB;

    create table member (
        birth_date date not null,
        day_pillar varchar(2),
        hour_pillar varchar(2),
        month_pillar varchar(2),
        solar_birth_date date,
        year_pillar varchar(2),
        created_at datetime(6) not null,
        id bigint not null auto_increment,
        birth_time varchar(10),
        calendar_type varchar(10) not null,
        gender varchar(10) not null,
        role varchar(10) not null,
        name varchar(20) not null,
        email varchar(100) not null,
        password varchar(100) not null,
        primary key (id)
    ) engine=InnoDB;

    create table member_pair_score (
        branch_score integer not null,
        day_master_score integer not null,
        ohaeng_score integer not null,
        total_score integer not null,
        calculated_at datetime(6) not null,
        id bigint not null auto_increment,
        member_high_id bigint not null,
        member_low_id bigint not null,
        primary key (id)
    ) engine=InnoDB;

    create table tarot_card (
        card_number integer not null,
        id bigint not null auto_increment,
        name varchar(20) not null,
        keywords varchar(100) not null,
        reversed_meaning varchar(1000) not null,
        upright_meaning varchar(1000) not null,
        image_path varchar(255),
        primary key (id)
    ) engine=InnoDB;

    create table tarot_draw (
        draw_date date not null,
        is_reversed bit not null,
        card_id bigint not null,
        checked_at datetime(6),
        drawn_at datetime(6) not null,
        id bigint not null auto_increment,
        member_id bigint not null,
        hit_result varchar(10),
        primary key (id)
    ) engine=InnoDB;

    alter table fortune_reading 
       add constraint uk_fortune_member_year_section unique (member_id, fortune_year, section);

    alter table friend_group 
       add constraint uk_friend_group_invite_code unique (invite_code);

    alter table group_member 
       add constraint uk_group_member unique (group_id, member_id);

    alter table group_record 
       add constraint uk_group_record unique (member_id, group_id);

    create index idx_gunghap_member_created 
       on gunghap (member_id, created_at);

    alter table interpretation 
       add constraint uk_interpretation_category_code unique (category, code);

    alter table member 
       add constraint uk_member_email unique (email);

    alter table member_pair_score 
       add constraint uk_member_pair unique (member_low_id, member_high_id);

    alter table tarot_card 
       add constraint uk_tarot_card_number unique (card_number);

    alter table tarot_draw 
       add constraint uk_tarot_draw_member_date unique (member_id, draw_date);

    alter table fortune_reading 
       add constraint FK9u1xcfmtd8whon0phshnw2xg5 
       foreign key (member_id) 
       references member (id);

    alter table friend_group 
       add constraint FKhxeykr1x26nrga57ba93r73hl 
       foreign key (owner_id) 
       references member (id);

    alter table group_member 
       add constraint FKrfnhju8qb5yaorqjtom16m6eg 
       foreign key (group_id) 
       references friend_group (id);

    alter table group_member 
       add constraint FKeamf7nngsg582uxwqgde8o28x 
       foreign key (member_id) 
       references member (id);

    alter table group_record 
       add constraint FKd6fnbry09dcm1dx8m3psqu393 
       foreign key (group_id) 
       references friend_group (id);

    alter table group_record 
       add constraint FKllns3iu8xo4e3hnv8b8jhlnmi 
       foreign key (member_id) 
       references member (id);

    alter table gunghap 
       add constraint FKahttny4k9ftfaxaqomk098l2g 
       foreign key (member_id) 
       references member (id);

    alter table member_pair_score 
       add constraint FKteiu5nocioknr3f0g626mt7dk 
       foreign key (member_high_id) 
       references member (id);

    alter table member_pair_score 
       add constraint FK9lhclom0lrgch0xogp4jppgl 
       foreign key (member_low_id) 
       references member (id);

    alter table tarot_draw 
       add constraint FK4dww3k7o0pjqjkg1g4vjsas4i 
       foreign key (card_id) 
       references tarot_card (id);

    alter table tarot_draw 
       add constraint FK8t0wivqod5ohkg552no8xsb7q 
       foreign key (member_id) 
       references member (id);
