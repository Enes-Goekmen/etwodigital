alter table inquiry add column submission_email varchar(255);
alter table inquiry add column office_mail_status varchar(30);
alter table inquiry add column confirmation_mail_status varchar(30);
alter table inquiry add column office_mail_started_at timestamp with time zone;
alter table inquiry add column confirmation_mail_started_at timestamp with time zone;

create index inquiry_office_mail_idx on inquiry(office_mail_status, id);
create index inquiry_confirmation_mail_idx on inquiry(confirmation_mail_status, id);
