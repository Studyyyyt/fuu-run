import { PageContainer, ProCard } from '@ant-design/pro-components';
import { Collapse, Tag, Alert, Typography, Divider, Table } from 'antd';
import React from 'react';
import {
  SettingOutlined,
  HomeOutlined,
  TagsOutlined,
  PictureOutlined,
  UserOutlined,
  FileTextOutlined,
  WalletOutlined,
  ExceptionOutlined,
  SafetyOutlined,
  CloudOutlined,
  MonitorOutlined,
  InfoCircleOutlined,
  ExclamationCircleOutlined,
  CheckCircleOutlined,
} from '@ant-design/icons';

const { Title, Paragraph, Text } = Typography;
const { Panel } = Collapse;

// 全局配置参数说明表
const configColumns = [
  { title: '参数名称', dataIndex: 'name', width: 160 },
  { title: '参数说明', dataIndex: 'desc', width: 200 },
  { title: '建议值', dataIndex: 'suggest', width: 120 },
  { title: '影响范围', dataIndex: 'impact' },
];

const configData = [
  {
    key: '1',
    name: '支付超时时间',
    desc: '用户下单后未支付的自动取消时间',
    suggest: '15分钟',
    impact: '影响订单支付流程，超时后订单自动取消并释放库存。时间过短可能导致用户来不及支付，过长则占用服务者资源。',
  },
  {
    key: '2',
    name: '自动完成时间',
    desc: '订单送达后自动确认完成的时间',
    suggest: '24小时',
    impact: '影响订单生命周期。服务者送达后，若用户未手动确认，到达此时间后系统自动完成订单并结算。',
  },
  {
    key: '3',
    name: '完成凭证上限',
    desc: '服务者上传完成凭证图片的最大数量',
    suggest: '3-5张',
    impact: '限制服务者上传凭证数量，防止恶意上传过多图片占用存储空间。',
  },
  {
    key: '4',
    name: '信用分上限',
    desc: '用户初始信用分值',
    suggest: '100分',
    impact: '新注册用户的初始信用分。信用分影响用户下单权限，分数过低会被限制下单。',
  },
  {
    key: '5',
    name: '信用分下限',
    desc: '用户允许的最低信用分值',
    suggest: '0分',
    impact: '当用户信用分低于此值时，系统将禁止该用户下单。',
  },
  {
    key: '6',
    name: '信用分扣除值',
    desc: '用户违规时每次扣除的信用分',
    suggest: '5-10分',
    impact: '影响违规成本。扣除值过高可能导致用户轻易被封禁，过低则缺乏约束力。',
  },
  {
    key: '7',
    name: '地址数量上限',
    desc: '用户可保存的地址簿数量上限',
    suggest: '10个',
    impact: '限制用户地址簿数量，防止无限增长。可根据实际业务需求调整。',
  },
];

// 小区管理参数说明
const communityColumns = [
  { title: '参数名称', dataIndex: 'name', width: 160 },
  { title: '参数说明', dataIndex: 'desc', width: 200 },
  { title: '配置建议', dataIndex: 'suggest', width: 150 },
  { title: '对小程序的影响', dataIndex: 'impact' },
];

const communityData = [
  {
    key: '1',
    name: '小区名称',
    desc: '社区/小区的显示名称',
    suggest: '与真实小区名一致',
    impact: '小程序端用户选择小区时显示的名称，影响用户识别和选择。',
  },
  {
    key: '2',
    name: '小区Logo',
    desc: '小区的标识图片',
    suggest: '300x300像素',
    impact: '小程序端小区列表中显示的图片，建议清晰、有辨识度。',
  },
  {
    key: '3',
    name: '平台收益占比',
    desc: '平台从每笔订单中抽取的佣金比例',
    suggest: '5%-20%',
    impact: '直接影响服务者收益。比例过高会降低服务者积极性，过低则平台难以维持运营。',
  },
  {
    key: '4',
    name: '底价',
    desc: '该小区的订单起步价格',
    suggest: '根据当地消费水平',
    impact: '小程序端下单时的最低订单金额，影响用户下单门槛。',
  },
  {
    key: '5',
    name: '状态',
    desc: '小区是否启用',
    suggest: '启用',
    impact: '禁用后，小程序端该小区不显示，用户无法选择该小区下单。',
  },
];

// 标签管理参数说明
const tagColumns = [
  { title: '参数名称', dataIndex: 'name', width: 160 },
  { title: '参数说明', dataIndex: 'desc', width: 200 },
  { title: '配置建议', dataIndex: 'suggest', width: 150 },
  { title: '对小程序的影响', dataIndex: 'impact' },
];

const tagData = [
  {
    key: '1',
    name: '标签名称',
    desc: '服务类型的具体名称',
    suggest: '简洁明了',
    impact: '小程序端下单时物品类型的选项，如"文件资料"、"餐饮外卖"等。',
  },
  {
    key: '2',
    name: '所属小区',
    desc: '该标签归属于哪个小区',
    suggest: '按需配置',
    impact: '不同小区可配置不同的标签，实现差异化服务。',
  },
  {
    key: '3',
    name: '服务类型',
    desc: '标签所属的大类服务',
    suggest: '帮取送/帮买/万能',
    impact: '决定该标签在哪个下单入口显示。帮取送、帮买、万能服务分别对应不同的下单页面。',
  },
  {
    key: '4',
    name: '分类',
    desc: '服务分类（家政/维修/代办）',
    suggest: '根据业务类型选择',
    impact: '影响小程序首页Tab分类展示。家政保洁、维修服务、服务代办三个分类分别展示不同的入口。',
  },
  {
    key: '5',
    name: '状态',
    desc: '标签是否启用',
    suggest: '启用',
    impact: '禁用后，小程序端不再显示该标签，用户无法选择。',
  },
];

const HelpPage: React.FC = () => {
  return (
    <PageContainer title="帮助文档" subTitle="管理后台功能配置与使用指南">
      <Alert
        message="使用提示"
        description="本文档详细介绍了管理后台每个模块的功能、参数含义及其对小程序端的影响。建议管理员在修改配置前先阅读相关说明。"
        type="info"
        showIcon
        style={{ marginBottom: 24 }}
      />

      <Collapse defaultActiveKey={['1']} accordion>
        {/* 全局配置 */}
        <Panel
          header={
            <span>
              <SettingOutlined style={{ marginRight: 8, color: '#1890ff' }} />
              <strong>全局配置</strong>
              <Tag color="blue" style={{ marginLeft: 8 }}>核心</Tag>
            </span>
          }
          key="1"
        >
          <Paragraph>
            全局配置是系统的核心参数设置，修改后会立即生效并影响所有用户。
            <Text type="warning"> 请谨慎修改！</Text>
          </Paragraph>
          <Table
            columns={configColumns}
            dataSource={configData}
            pagination={false}
            size="small"
            bordered
          />
          <Divider />
          <Alert
            message="配置建议"
            description="首次部署时，建议使用默认值。运营一段时间后再根据实际数据调整。修改支付超时时间和自动完成时间时，需考虑用户的平均操作时长。"
            type="success"
            showIcon
            icon={<CheckCircleOutlined />}
          />
        </Panel>

        {/* 微信支付配置 */}
        <Panel
          header={
            <span>
              <WalletOutlined style={{ marginRight: 8, color: '#f5222d' }} />
              <strong>微信支付配置</strong>
              <Tag color="red" style={{ marginLeft: 8 }}>支付</Tag>
            </span>
          }
          key="wxpay"
        >
          <Paragraph>
            微信支付配置决定小程序能否正常完成支付流程。
            <Text type="warning"> 配置错误会导致支付失败！</Text>
          </Paragraph>

          <Title level={5}>1. 参数说明</Title>
          <Table
            columns={[
              { title: '参数名称', dataIndex: 'name', width: 160 },
              { title: '参数说明', dataIndex: 'desc', width: 220 },
              { title: '获取方式', dataIndex: 'how' },
            ]}
            dataSource={[
              { key: '1', name: '微信支付 AppID', desc: '通常与小程序 AppID 相同', how: '微信公众平台 → 开发管理 → 开发设置' },
              { key: '2', name: '商户号', desc: '微信支付商户唯一标识', how: '微信支付商户平台 → 账户中心 → 商户信息' },
              { key: '3', name: 'APIv3 密钥', desc: '32位随机字符串，用于 API 请求签名', how: '商户平台 → API安全 → 设置 APIv3 密钥' },
              { key: '4', name: '公钥 ID', desc: '微信支付公钥的唯一标识', how: '商户平台 → API安全 → 管理公钥 → 查看公钥ID' },
              { key: '5', name: '支付回调地址', desc: '用户支付成功后微信通知后端的地址', how: '需使用 HTTPS 域名，如 https://你的域名/notify/payNotify' },
              { key: '6', name: '退款回调地址', desc: '退款成功后微信通知后端的地址', how: '需使用 HTTPS 域名，如 https://你的域名/notify/refundNotify' },
            ]}
            pagination={false}
            size="small"
            bordered
          />

          <Divider />
          <Title level={5}>2. 证书准备</Title>
          <Paragraph>
            除上述参数外，还需要准备以下证书文件，放置到服务器的 <Text code>deploy/cert/</Text> 目录下：
          </Paragraph>
          <ul>
            <li><strong>apiclient_key.pem</strong>：商户 API 私钥，从商户平台下载</li>
            <li><strong>apiclient_cert.pem</strong>：商户 API 证书，从商户平台下载</li>
            <li><strong>wxpay_public_key.pem</strong>：微信支付公钥，从商户平台下载</li>
          </ul>

          <Divider />
          <Title level={5}>3. 配置步骤</Title>
          <Paragraph>
            微信支付参数通过 <Text code>deploy/.env</Text> 文件配置，<strong>不需要</strong>在管理后台填写。
          </Paragraph>
          <ol>
            <li>编辑 <Text code>deploy/.env</Text> 文件，填写以下参数：
              <ul>
                <li><Text code>WX_PAY_APPID</Text>：微信支付 AppID（通常与小程序 AppID 相同）</li>
                <li><Text code>WX_PAY_MCHID</Text>：微信支付商户号</li>
                <li><Text code>WX_PAY_APIV3KEY</Text>：APIv3 密钥</li>
                <li><Text code>WX_PAY_PUBLIC_KEY_ID</Text>：公钥 ID</li>
                <li><Text code>WX_PAY_RETURN_URL</Text>：支付回调地址（HTTPS）</li>
                <li><Text code>WX_PAY_REFUND_URL</Text>：退款回调地址（HTTPS）</li>
              </ul>
            </li>
            <li>将证书文件（apiclient_key.pem、apiclient_cert.pem、wxpay_public_key.pem）放到 <Text code>deploy/cert/</Text> 目录</li>
            <li>重新构建部署：<Text code>docker compose down && docker compose up -d --build</Text></li>
          </ol>

          <Alert
            message="重要提示"
            description={
              <ul style={{ margin: 0, paddingLeft: 20 }}>
                <li>回调地址必须使用 HTTPS，且域名需要备案</li>
                <li>APIv3 密钥和公钥 ID 是成对使用的，不要混用不同商户号的配置</li>
                <li>修改 .env 后需要重新构建部署才能生效</li>
                <li>测试支付时，开发版会显示调试二维码，体验版/线上版才会直接唤起支付弹窗</li>
              </ul>
            }
            type="warning"
            showIcon
            icon={<ExclamationCircleOutlined />}
          />
        </Panel>

        {/* 部署指南 */}
        <Panel
          header={
            <span>
              <CloudOutlined style={{ marginRight: 8, color: '#1890ff' }} />
              <strong>部署指南</strong>
              <Tag color="blue" style={{ marginLeft: 8 }}>运维</Tag>
            </span>
          }
          key="deploy"
        >
          <Paragraph>
            本项目使用 Docker 进行部署，新手用户只需按照以下步骤操作即可完成部署。
          </Paragraph>

          <Title level={5}>1. 环境准备</Title>
          <ul>
            <li>安装 Docker 和 Docker Compose</li>
            <li>准备一台云服务器（推荐 2核4G 以上）</li>
            <li>准备一个已备案的域名（用于 HTTPS 回调）</li>
          </ul>

          <Title level={5}>2. 配置步骤</Title>
          <ol>
            <li>进入 <Text code>deploy/</Text> 目录</li>
            <li>编辑 <Text code>.env</Text> 文件，填写数据库密码、JWT密钥、微信小程序配置等</li>
            <li>将微信支付证书放入 <Text code>cert/</Text> 目录</li>
            <li>执行 <Text code>./deploy.sh</Text> 一键启动</li>
          </ol>

          <Alert
            message="详细文档"
            description="完整的部署文档请查看项目根目录下的 docs/部署指南.md 文件，内含每个参数的详细说明和常见问题解答。"
            type="info"
            showIcon
          />
        </Panel>

        {/* 小区管理 */}
        <Panel
          header={
            <span>
              <HomeOutlined style={{ marginRight: 8, color: '#52c41a' }} />
              <strong>小区管理</strong>
              <Tag color="green" style={{ marginLeft: 8 }}>业务核心</Tag>
            </span>
          }
          key="2"
        >
          <Paragraph>
            小区是平台运营的基本单位。每个小区独立配置价格、标签和服务，用户必须在选择小区后才能下单。
          </Paragraph>
          <Title level={5}>1. 小区列表</Title>
          <Paragraph>
            展示所有已配置的小区，支持新增、编辑、删除操作。
            <Text type="secondary">注意：删除小区会级联删除该小区下的所有区域和标签，请谨慎操作。</Text>
          </Paragraph>
          <Table
            columns={communityColumns}
            dataSource={communityData}
            pagination={false}
            size="small"
            bordered
          />
          <Divider />
          <Title level={5}>2. 区域管理</Title>
          <Paragraph>
            区域是小区内的细分地理范围，如"1号楼"、"2号楼"等。区域用于：
          </Paragraph>
          <ul>
            <li>用户填写地址时选择具体区域</li>
            <li>服务者接单时判断是否在服务范围内</li>
            <li>统计各区域的订单分布</li>
          </ul>
          <Alert
            message="配置建议"
            description="建议按楼栋或功能区划分区域，名称尽量使用用户熟知的叫法，方便用户选择。"
            type="info"
            showIcon
          />
        </Panel>

        {/* 标签管理 */}
        <Panel
          header={
            <span>
              <TagsOutlined style={{ marginRight: 8, color: '#722ed1' }} />
              <strong>标签管理</strong>
              <Tag color="purple" style={{ marginLeft: 8 }}>业务配置</Tag>
            </span>
          }
          key="3"
        >
          <Paragraph>
            标签定义了用户下单时可以选择的"物品类型"，是连接用户需求与服务者能力的关键配置。
          </Paragraph>
          <Table
            columns={tagColumns}
            dataSource={tagData}
            pagination={false}
            size="small"
            bordered
          />
          <Divider />
          <Alert
            message="标签配置最佳实践"
            description={
              <ul style={{ margin: 0, paddingLeft: 20 }}>
                <li>标签名称要简洁具体，让用户一眼明白</li>
                <li>不同小区可以根据需求配置不同的标签组合</li>
                <li>服务类型和分类的组合决定标签在小程序的展示位置</li>
                <li>建议每个服务类型下配置5-10个常用标签</li>
              </ul>
            }
            type="success"
            showIcon
          />
        </Panel>

        {/* 轮播图管理 */}
        <Panel
          header={
            <span>
              <PictureOutlined style={{ marginRight: 8, color: '#fa8c16' }} />
              <strong>轮播图管理</strong>
              <Tag color="orange" style={{ marginLeft: 8 }}>营销</Tag>
            </span>
          }
          key="4"
        >
          <Paragraph>
            轮播图展示在小程序首页顶部，是用户进入小程序后首先看到的内容，适合展示活动公告、推广信息等。
          </Paragraph>
          <Title level={5}>配置说明</Title>
          <ul>
            <li>
              <strong>图片地址</strong>：支持外部URL或OSS上传的图片链接。建议尺寸 750x300 像素。
            </li>
            <li>
              <strong>跳转链接</strong>：点击轮播图后跳转的目标页面，可为空。
            </li>
            <li>
              <strong>排序</strong>：数字越小越靠前显示。
            </li>
            <li>
              <strong>状态</strong>：禁用后该轮播图不在小程序显示。
            </li>
          </ul>
          <Alert
            message="注意事项"
            description="轮播图图片建议使用压缩后的图片，单张大小不超过500KB，避免影响小程序加载速度。"
            type="warning"
            showIcon
            icon={<ExclamationCircleOutlined />}
          />
        </Panel>

        {/* 用户管理 */}
        <Panel
          header={
            <span>
              <UserOutlined style={{ marginRight: 8, color: '#13c2c2' }} />
              <strong>用户管理</strong>
              <Tag color="cyan" style={{ marginLeft: 8 }}>运营</Tag>
            </span>
          }
          key="5"
        >
          <Paragraph>用户管理分为 PC端用户 和 小程序端用户 两个维度。</Paragraph>

          <Title level={5}>1. PC端用户（管理员/运营人员）</Title>
          <ul>
            <li><strong>用户类型</strong>：超级管理员拥有所有权限；社区管理员只能管理指定小区的数据。</li>
            <li><strong>绑定小区</strong>：社区管理员必须绑定一个小区，否则无法查看任何数据。</li>
            <li><strong>状态</strong>：禁用后该用户无法登录后台。</li>
          </ul>

          <Title level={5}>2. 小程序端用户（普通用户/服务者）</Title>
          <ul>
            <li><strong>用户类型</strong>：普通用户可下单；服务者可接单。</li>
            <li><strong>实名认证</strong>：用户上传的身份证、工作证信息，用于身份核验。</li>
            <li><strong>信用分</strong>：根据用户行为动态计算，影响下单权限。</li>
            <li><strong>状态</strong>：禁用后该用户无法使用小程序。</li>
          </ul>

          <Alert
            message="权限说明"
            description="超级管理员可以看到所有数据，社区管理员只能看到绑定小区的数据。请根据实际运营需求合理分配用户类型。"
            type="info"
            showIcon
          />
        </Panel>

        {/* 订单管理 */}
        <Panel
          header={
            <span>
              <FileTextOutlined style={{ marginRight: 8, color: '#eb2f96' }} />
              <strong>订单管理</strong>
              <Tag color="magenta" style={{ marginLeft: 8 }}>核心业务</Tag>
            </span>
          }
          key="6"
        >
          <Paragraph>
            订单管理是整个平台的核心功能，涵盖了订单的全生命周期管理。
          </Paragraph>

          <Title level={5}>订单状态流转</Title>
          <div style={{ marginBottom: 16 }}>
            <Tag>待支付</Tag> → <Tag color="gold">待接单</Tag> → <Tag color="blue">待配送</Tag> → <Tag color="cyan">配送中</Tag> → <Tag color="green">已完成</Tag>
          </div>
          <ul>
            <li><strong>待支付</strong>：用户已提交订单但未付款，超时后自动取消。</li>
            <li><strong>待接单</strong>：已支付，等待服务者接单。</li>
            <li><strong>待配送</strong>：服务者已接单，准备开始服务。</li>
            <li><strong>配送中</strong>：服务者正在进行服务。</li>
            <li><strong>已完成</strong>：服务完成，订单结束。</li>
            <li><strong>已取消</strong>：订单被取消（用户取消或超时取消）。</li>
          </ul>

          <Title level={5}>管理操作</Title>
          <ul>
            <li><strong>查看详情</strong>：查看订单的完整信息，包括用户信息、地址、费用明细等。</li>
            <li><strong>取消订单</strong>：管理员可强制取消异常订单。</li>
            <li><strong>导出数据</strong>：支持导出订单数据进行统计分析。</li>
          </ul>
        </Panel>

        {/* 资金管理 */}
        <Panel
          header={
            <span>
              <WalletOutlined style={{ marginRight: 8, color: '#f5222d' }} />
              <strong>资金管理</strong>
              <Tag color="red" style={{ marginLeft: 8 }}>财务</Tag>
            </span>
          }
          key="7"
        >
          <Paragraph>
            资金管理模块负责平台的所有资金流转，包括用户钱包、服务者收益、提现申请等。
          </Paragraph>

          <Title level={5}>1. 钱包管理</Title>
          <ul>
            <li>查看所有用户的钱包余额和交易记录。</li>
            <li>支持手动调整用户余额（需谨慎操作并记录原因）。</li>
          </ul>

          <Title level={5}>2. 提现申请</Title>
          <ul>
            <li>服务者提交提现申请后在此审核。</li>
            <li>审核通过后，系统自动打款到服务者绑定的微信账户。</li>
            <li>可查看提现记录和打款状态。</li>
          </ul>

          <Title level={5}>3. 资金流水</Title>
          <ul>
            <li>记录平台所有的资金变动，包括订单收入、提现支出、平台抽成等。</li>
            <li>支持按时间、类型、用户等条件筛选查询。</li>
          </ul>

          <Alert
            message="安全提示"
            description="涉及资金的操作请谨慎执行。建议定期对账，确保平台资金安全。提现审核需人工确认，避免恶意提现。"
            type="warning"
            showIcon
            icon={<ExclamationCircleOutlined />}
          />
        </Panel>

        {/* 工单处理 */}
        <Panel
          header={
            <span>
              <ExceptionOutlined style={{ marginRight: 8, color: '#fa541c' }} />
              <strong>工单处理</strong>
              <Tag color="volcano" style={{ marginLeft: 8 }}>运营支撑</Tag>
            </span>
          }
          key="8"
        >
          <Title level={5}>1. 服务者认证</Title>
          <Paragraph>
            用户申请成为服务者后，提交的资料在此审核。
          </Paragraph>
          <ul>
            <li><strong>待审核</strong>：新提交的申请，需管理员尽快处理。</li>
            <li><strong>审核通过</strong>：用户获得服务者身份，可以接单。</li>
            <li><strong>审核拒绝</strong>：需填写拒绝原因，用户可重新提交。</li>
          </ul>
          <Alert
            message="审核要点"
            description="审核时请确认用户上传的身份证/工作证照片清晰可见，信息真实有效。审核通过前，用户只能下单不能接单。"
            type="info"
            showIcon
          />

          <Divider />

          <Title level={5}>2. 订单申诉</Title>
          <Paragraph>
            用户对订单有异议时可提交申诉，管理员在此处理。
          </Paragraph>
          <ul>
            <li><strong>申诉类型</strong>：服务质量问题、费用争议、物品损坏等。</li>
            <li><strong>处理流程</strong>：查看申诉详情 → 核实情况 → 做出裁决 → 通知双方。</li>
            <li><strong>处理结果</strong>：可判定责任方，必要时进行退款或补偿。</li>
          </ul>
        </Panel>

        {/* 权限管理 */}
        <Panel
          header={
            <span>
              <SafetyOutlined style={{ marginRight: 8, color: '#2f4554' }} />
              <strong>权限管理</strong>
              <Tag style={{ marginLeft: 8 }}>系统</Tag>
            </span>
          }
          key="9"
        >
          <Paragraph>
            权限管理基于 RBAC（基于角色的访问控制）模型，通过角色-权限-菜单的关联实现细粒度控制。
          </Paragraph>

          <Title level={5}>1. 角色管理</Title>
          <ul>
            <li><strong>超级管理员</strong>：拥有所有权限，可管理所有数据。</li>
            <li><strong>社区管理员</strong>：只能管理绑定小区的数据，无系统配置权限。</li>
            <li><strong>自定义角色</strong>：可根据业务需求创建新的角色并分配权限。</li>
          </ul>

          <Title level={5}>2. 菜单管理</Title>
          <ul>
            <li>控制后台菜单的显示和隐藏。</li>
            <li>可分配菜单权限给不同角色。</li>
            <li>菜单顺序和图标可自定义。</li>
          </ul>

          <Alert
            message="安全建议"
            description="超级管理员密码应定期更换。社区管理员的绑定小区应根据实际管辖范围设置，避免数据越权。"
            type="warning"
            showIcon
          />
        </Panel>

        {/* OSS管理 */}
        <Panel
          header={
            <span>
              <CloudOutlined style={{ marginRight: 8, color: '#1890ff' }} />
              <strong>OSS管理</strong>
              <Tag color="blue" style={{ marginLeft: 8 }}>文件存储</Tag>
            </span>
          }
          key="10"
        >
          <Title level={5}>1. OSS配置</Title>
          <Paragraph>
            配置对象存储服务的连接参数，用于存储图片、文件等资源。
          </Paragraph>
          <ul>
            <li><strong>存储类型</strong>：支持七牛云等主流云存储服务商。</li>
            <li><strong>AccessKey/SecretKey</strong>：云存储服务商提供的API密钥。</li>
            <li><strong>Bucket名称</strong>：存储空间名称。</li>
            <li><strong>域名</strong>：文件访问域名，需确保小程序可以正常访问。</li>
          </ul>

          <Title level={5}>2. 文件管理</Title>
          <ul>
            <li>查看和管理已上传的文件。</li>
            <li>支持批量删除无用文件释放存储空间。</li>
          </ul>

          <Alert
            message="配置注意"
            description="修改OSS配置后，之前上传的文件链接可能失效。建议在系统部署初期就确定好存储方案。域名需要配置HTTPS，否则小程序端无法正常加载图片。"
            type="info"
            showIcon
            icon={<InfoCircleOutlined />}
          />
        </Panel>

        {/* 系统监控 */}
        <Panel
          header={
            <span>
              <MonitorOutlined style={{ marginRight: 8, color: '#52c41a' }} />
              <strong>系统监控</strong>
              <Tag color="green" style={{ marginLeft: 8 }}>运维</Tag>
            </span>
          }
          key="11"
        >
          <Paragraph>
            系统监控提供服务器运行状态的实时监控，帮助管理员及时发现和解决问题。
          </Paragraph>
          <ul>
            <li><strong>在线用户</strong>：当前登录后台的管理员列表。</li>
            <li><strong>数据监控</strong>：数据库连接池状态、SQL执行统计。</li>
            <li><strong>服务监控</strong>：服务器CPU、内存、磁盘使用情况。</li>
            <li><strong>日志管理</strong>：系统运行日志查询，支持按级别筛选。</li>
          </ul>
          <Alert
            message="使用建议"
            description="定期检查系统监控页面，关注CPU和内存使用率。当在线用户异常增多时，需排查是否有暴力破解攻击。"
            type="success"
            showIcon
          />
        </Panel>
      </Collapse>

      <Divider />

      <ProCard title="快速上手" headerBordered>
        <Title level={5}>新平台初始化步骤</Title>
        <ol>
          <li>
            <strong>配置全局参数</strong>：进入「系统管理 → 全局配置」，设置支付超时时间、自动完成时间等核心参数。
          </li>
          <li>
            <strong>添加小区</strong>：进入「小区管理 → 小区管理」，添加至少一个小区，设置起步价和平台抽成比例。
          </li>
          <li>
            <strong>划分区域</strong>：进入「小区管理 → 区域管理」，为每个小区添加区域（如楼栋）。
          </li>
          <li>
            <strong>配置标签</strong>：进入「标签管理」，为每个小区配置服务标签，确保小程序端有选项可用。
          </li>
          <li>
            <strong>上传轮播图</strong>：进入「系统管理 → 轮播图管理」，上传首页轮播图。
          </li>
          <li>
            <strong>创建管理员</strong>：进入「用户管理 → PC端」，添加社区管理员并绑定对应小区。
          </li>
          <li>
            <strong>配置OSS</strong>：进入「OSS管理 → OSS配置」，配置图片存储服务。
          </li>
        </ol>
        <Alert
          message="完成以上步骤后，小程序端即可正常使用。"
          type="success"
          showIcon
          style={{ marginTop: 16 }}
        />
      </ProCard>
    </PageContainer>
  );
};

export default HelpPage;
